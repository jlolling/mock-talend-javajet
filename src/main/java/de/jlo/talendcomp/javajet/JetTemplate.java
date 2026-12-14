package de.jlo.talendcomp.javajet;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import org.talend.core.model.process.INode;
import org.talend.designer.codegen.config.CodeGeneratorArgument;

/**
 * A javajet template translated to Java and compiled. It generates job code
 * for a (fake) node like Talend Studio does.
 *
 * <pre>
 * JetTemplate template = JetTemplate.load(Paths.get("src/main/components/tMyComp/tMyComp_begin.javajet"));
 * String code = template.generate(node);
 * </pre>
 *
 * Compile errors and exceptions thrown by the template code name the template file and line.
 */
public class JetTemplate {

	public static final String GENERATED_PACKAGE = "jetgen";

	private final String templateName;
	private final JetTranslator translator;
	private final String javaSource;
	private final String className;
	private Class<? extends JetGenerator> generatorClass;

	private JetTemplate(String templateName, String content) {
		this.templateName = templateName;
		this.translator = new JetTranslator(templateName, content);
		this.className = GENERATED_PACKAGE + "." + toClassName(templateName);
		this.javaSource = translator.translate(GENERATED_PACKAGE, toClassName(templateName));
	}

	/**
	 * Reads, translates and compiles a javajet file.
	 */
	public static JetTemplate load(Path javajetFile) {
		return load(javajetFile, new JavaSourceCompiler());
	}

	public static JetTemplate load(Path javajetFile, JavaSourceCompiler compiler) {
		return compile(javajetFile.getFileName().toString(), read(javajetFile), compiler);
	}

	/**
	 * Translates and compiles template content.
	 * @param templateName file name of the template, used in error messages
	 * @param content the javajet content
	 */
	public static JetTemplate compile(String templateName, String content) {
		return compile(templateName, content, new JavaSourceCompiler());
	}

	public static JetTemplate compile(String templateName, String content, JavaSourceCompiler compiler) {
		Map<String, String> templates = new LinkedHashMap<>();
		templates.put(templateName, content);
		return compileAll(templates, compiler).get(templateName);
	}

	/**
	 * Translates and compiles several templates in one compiler run (faster than one by one).
	 * @param templates template name (file name) -&gt; content
	 * @return template name -&gt; compiled template
	 */
	public static Map<String, JetTemplate> compileAll(Map<String, String> templates, JavaSourceCompiler compiler) {
		Map<String, JetTemplate> result = new LinkedHashMap<>();
		Map<String, JetTemplate> byClass = new LinkedHashMap<>();
		Map<String, String> sources = new LinkedHashMap<>();
		for (Map.Entry<String, String> entry : templates.entrySet()) {
			JetTemplate t = new JetTemplate(entry.getKey(), entry.getValue());
			if (byClass.containsKey(t.className)) {
				throw new JetTemplateException("Two templates with the same name: " + entry.getKey());
			}
			result.put(entry.getKey(), t);
			byClass.put(t.className, t);
			sources.put(t.className, t.javaSource);
		}
		Map<String, Class<?>> classes = compiler.compile(sources, (className, line) -> {
			JetTemplate t = byClass.get(className);
			if (t == null) {
				return className + ":" + line;
			}
			return t.describeLine(line);
		});
		for (JetTemplate t : result.values()) {
			t.generatorClass = classes.get(t.className).asSubclass(JetGenerator.class);
		}
		return result;
	}

	static String read(Path file) {
		try {
			return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new JetTemplateException("Cannot read template " + file + ": " + e.getMessage(), e);
		}
	}

	static String toClassName(String templateName) {
		String name = templateName;
		int pos = name.lastIndexOf('.');
		if (pos > 0) {
			name = name.substring(0, pos);
		}
		StringBuilder sb = new StringBuilder();
		for (char c : name.toCharArray()) {
			sb.append(Character.isJavaIdentifierPart(c) ? c : '_');
		}
		if (sb.length() == 0 || Character.isJavaIdentifierStart(sb.charAt(0)) == false) {
			sb.insert(0, '_');
		}
		return sb.toString();
	}

	private String describeLine(long sourceLine) {
		int templateLine = translator.getTemplateLine(sourceLine);
		if (templateLine > 0) {
			return templateName + ":" + templateLine;
		}
		return templateName + " (generated frame, line " + sourceLine + ")";
	}

	/**
	 * Generates the job code for the node.
	 */
	public String generate(INode node) {
		CodeGeneratorArgument argument = new CodeGeneratorArgument();
		argument.setArgument(node);
		return generate(argument);
	}

	/**
	 * Generates the job code with a prepared argument.
	 * Exceptions thrown by the template code are wrapped into a {@link JetTemplateException}
	 * whose message names the template line.
	 */
	public String generate(CodeGeneratorArgument argument) {
		JetGenerator generator;
		try {
			generator = generatorClass.getDeclaredConstructor().newInstance();
		} catch (InstantiationException | IllegalAccessException | NoSuchMethodException e) {
			throw new JetTemplateException("Cannot create generator for " + templateName, e);
		} catch (InvocationTargetException e) {
			throw new JetTemplateException("Cannot create generator for " + templateName, e.getCause());
		}
		try {
			return generator.generate(argument);
		} catch (RuntimeException e) {
			String location = templateName;
			for (StackTraceElement ste : e.getStackTrace()) {
				if (className.equals(ste.getClassName())) {
					location = describeLine(ste.getLineNumber());
					break;
				}
			}
			throw new JetTemplateException(location + ": " + e, e);
		}
	}

	public String getTemplateName() {
		return templateName;
	}

	/**
	 * @return the Java source the template was translated to (helps to debug the template code)
	 */
	public String getJavaSource() {
		return javaSource;
	}

}
