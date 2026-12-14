package de.jlo.talendcomp.javajet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.talend.core.model.process.INode;

import de.jlo.talendcomp.javajet.mock.ComponentDescriptor;
import de.jlo.talendcomp.javajet.mock.FakeNode;

/**
 * A component folder: the descriptor and all javajet templates
 * (<code>&lt;Name&gt;_begin.javajet</code>, <code>_main</code>, <code>_end</code>, <code>_finally</code> ...),
 * compiled together.
 *
 * <pre>
 * JetComponent comp = JetComponent.load(Paths.get("src/main/components/tMyComp"));
 * FakeNode node = comp.createNode("tMyComp_1").setParam("FILE", "\"/tmp/x.json\"");
 * String begin = comp.generate(JetComponent.BEGIN, node);
 * </pre>
 */
public class JetComponent {

	public static final String BEGIN = "begin";
	public static final String MAIN = "main";
	public static final String END = "end";
	public static final String FINALLY = "finally";

	private final Path folder;
	private final String componentName;
	private final ComponentDescriptor descriptor;
	private final Map<String, JetTemplate> templates = new LinkedHashMap<>();

	private JetComponent(Path folder, String componentName, ComponentDescriptor descriptor) {
		this.folder = folder;
		this.componentName = componentName;
		this.descriptor = descriptor;
	}

	/**
	 * Loads the descriptor and compiles all templates of the component folder.
	 */
	public static JetComponent load(Path componentFolder) {
		return load(componentFolder, new JavaSourceCompiler());
	}

	public static JetComponent load(Path componentFolder, JavaSourceCompiler compiler) {
		String name = componentFolder.getFileName().toString();
		Path descriptorFile = componentFolder.resolve(name + "_java.xml");
		ComponentDescriptor descriptor = Files.exists(descriptorFile) ? ComponentDescriptor.load(descriptorFile) : null;
		JetComponent component = new JetComponent(componentFolder, name, descriptor);
		Map<String, String> contents = new LinkedHashMap<>();
		Map<String, String> phaseByFile = new LinkedHashMap<>();
		for (Path file : listTemplates(componentFolder, name)) {
			String fileName = file.getFileName().toString();
			String phase = fileName.substring(name.length() + 1, fileName.length() - ".javajet".length());
			contents.put(fileName, JetTemplate.read(file));
			phaseByFile.put(fileName, phase);
		}
		if (contents.isEmpty()) {
			throw new JetTemplateException("No templates " + name + "_*.javajet found in " + componentFolder);
		}
		Map<String, JetTemplate> compiled = JetTemplate.compileAll(contents, compiler);
		for (Map.Entry<String, JetTemplate> e : compiled.entrySet()) {
			component.templates.put(phaseByFile.get(e.getKey()), e.getValue());
		}
		return component;
	}

	/**
	 * Loads all components of a components folder (e.g. src/main/components) with one
	 * compiler run. Fails with a {@link JetTemplateException} listing all compile errors.
	 * @return component name -&gt; component
	 */
	public static Map<String, JetComponent> loadAll(Path componentsFolder) {
		JavaSourceCompiler compiler = new JavaSourceCompiler();
		Map<String, JetComponent> result = new LinkedHashMap<>();
		List<Path> folders = new ArrayList<>();
		try (Stream<Path> stream = Files.list(componentsFolder)) {
			stream.filter(Files::isDirectory).sorted().forEach(folders::add);
		} catch (IOException e) {
			throw new JetTemplateException("Cannot list components in " + componentsFolder + ": " + e.getMessage(), e);
		}
		StringBuilder errors = new StringBuilder();
		for (Path folder : folders) {
			try {
				JetComponent c = load(folder, compiler);
				result.put(c.getComponentName(), c);
			} catch (JetTemplateException e) {
				errors.append(folder.getFileName()).append(": ").append(e.getMessage()).append('\n');
			}
		}
		if (errors.length() > 0) {
			throw new JetTemplateException(errors.toString().trim());
		}
		return result;
	}

	private static List<Path> listTemplates(Path folder, String name) {
		List<Path> result = new ArrayList<>();
		try (Stream<Path> stream = Files.list(folder)) {
			stream.filter(p -> {
				String f = p.getFileName().toString();
				return f.startsWith(name + "_") && f.endsWith(".javajet");
			}).sorted((a, b) -> {
				int c = Integer.compare(phaseRank(a, name), phaseRank(b, name));
				return c != 0 ? c : a.compareTo(b);
			}).forEach(result::add);
		} catch (IOException e) {
			throw new JetTemplateException("Cannot list templates in " + folder + ": " + e.getMessage(), e);
		}
		return result;
	}

	private static int phaseRank(Path file, String name) {
		String f = file.getFileName().toString();
		String phase = f.substring(name.length() + 1, f.length() - ".javajet".length());
		switch (phase) {
		case BEGIN: return 0;
		case MAIN: return 1;
		case END: return 2;
		case FINALLY: return 3;
		default: return 4;
		}
	}

	/**
	 * Creates a node with all parameters at their defaults (see {@link ComponentDescriptor#createNode(String)}).
	 */
	public FakeNode createNode(String uniqueName) {
		if (descriptor == null) {
			return new FakeNode(uniqueName, componentName);
		}
		return descriptor.createNode(uniqueName);
	}

	public boolean hasPhase(String phase) {
		return templates.containsKey(phase);
	}

	/**
	 * @return the phases with a template, e.g. begin, main, end
	 */
	public List<String> getPhases() {
		return Collections.unmodifiableList(new ArrayList<>(templates.keySet()));
	}

	public JetTemplate getTemplate(String phase) {
		JetTemplate t = templates.get(phase);
		if (t == null) {
			throw new JetTemplateException(componentName + " has no template for phase " + phase);
		}
		return t;
	}

	/**
	 * Generates the code of one phase. Returns an empty String if the component has no template for it.
	 */
	public String generate(String phase, INode node) {
		JetTemplate t = templates.get(phase);
		if (t == null) {
			return "";
		}
		return t.generate(node);
	}

	/**
	 * Generates the code of all phases.
	 * @return phase -&gt; generated code
	 */
	public Map<String, String> generateAll(INode node) {
		Map<String, String> result = new LinkedHashMap<>();
		for (Map.Entry<String, JetTemplate> e : templates.entrySet()) {
			result.put(e.getKey(), e.getValue().generate(node));
		}
		return result;
	}

	public String getComponentName() {
		return componentName;
	}

	public ComponentDescriptor getDescriptor() {
		return descriptor;
	}

	public Path getFolder() {
		return folder;
	}

}
