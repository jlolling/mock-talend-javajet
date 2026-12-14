package de.jlo.talendcomp.javajet;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.JavaFileObject.Kind;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/**
 * Compiles Java source code in memory and loads the classes.
 * Used for the classes translated from javajet templates and can also be used
 * to compile the generated job code in tests.
 * <p>
 * The class path is the class path of the running JVM. Maven Surefire starts the
 * tests with a manifest-only jar, its Class-Path entries are resolved as well.
 */
public class JavaSourceCompiler {

	private final List<String> classPath = new ArrayList<>();
	private final ClassLoader parentClassLoader;

	public JavaSourceCompiler() {
		this(Thread.currentThread().getContextClassLoader() != null
				? Thread.currentThread().getContextClassLoader()
				: JavaSourceCompiler.class.getClassLoader());
	}

	public JavaSourceCompiler(ClassLoader parentClassLoader) {
		this.parentClassLoader = parentClassLoader;
		classPath.addAll(getRuntimeClassPath());
	}

	/**
	 * Adds a jar or class folder to the class path used for compiling.
	 * The classes must also be available in the parent class loader to run the code.
	 */
	public JavaSourceCompiler addClassPath(String entry) {
		if (entry != null && classPath.contains(entry) == false) {
			classPath.add(entry);
		}
		return this;
	}

	public List<String> getClassPath() {
		return classPath;
	}

	/**
	 * Compiles one class.
	 * @param className fully qualified class name
	 * @param source Java source code
	 * @return the loaded class
	 */
	public Class<?> compile(String className, String source) {
		Map<String, String> sources = new LinkedHashMap<>();
		sources.put(className, source);
		return compile(sources, null).get(className);
	}

	/**
	 * Describes a position in the compiled sources for error messages.
	 */
	@FunctionalInterface
	public interface LocationMapper {

		/**
		 * @param className fully qualified name of the class the error is in
		 * @param line 1-based line in its source
		 * @return e.g. MyTemplate.javajet:12
		 */
		String describe(String className, long line);

	}

	/**
	 * Compiles several classes together.
	 * @param sources fully qualified class name -&gt; source code
	 * @param locationMapper describes a source position in error messages, can be null
	 * @return fully qualified class name -&gt; loaded class (also contains inner classes)
	 */
	public Map<String, Class<?>> compile(Map<String, String> sources, LocationMapper locationMapper) {
		JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
		if (compiler == null) {
			throw new JetTemplateException("No Java compiler available: the tests must run with a JDK, not a JRE");
		}
		DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
		StandardJavaFileManager standardManager = compiler.getStandardFileManager(diagnostics, Locale.ENGLISH, StandardCharsets.UTF_8);
		MemoryFileManager fileManager = new MemoryFileManager(standardManager);
		List<JavaFileObject> units = new ArrayList<>();
		for (Map.Entry<String, String> entry : sources.entrySet()) {
			units.add(new SourceFile(entry.getKey(), entry.getValue()));
		}
		if (locationMapper == null) {
			locationMapper = (className, line) -> className + ".java:" + line;
		}
		List<String> options = new ArrayList<>();
		options.add("-classpath");
		options.add(String.join(File.pathSeparator, classPath));
		options.add("-proc:none");
		options.add("-nowarn");
		options.add("-g");
		boolean ok;
		try {
			ok = compiler.getTask(null, fileManager, diagnostics, options, null, units).call();
		} finally {
			try {
				fileManager.close();
			} catch (IOException e) {
				// ignore
			}
		}
		if (ok == false) {
			StringBuilder sb = new StringBuilder("Compile failed:");
			for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
				if (d.getKind() != Diagnostic.Kind.ERROR) {
					continue;
				}
				String className = d.getSource() instanceof SourceFile ? ((SourceFile) d.getSource()).className : "?";
				sb.append('\n').append(locationMapper.describe(className, d.getLineNumber()))
					.append(": ").append(d.getMessage(Locale.ENGLISH));
			}
			throw new JetTemplateException(sb.toString());
		}
		MemoryClassLoader loader = new MemoryClassLoader(parentClassLoader, fileManager.classes);
		Map<String, Class<?>> result = new HashMap<>();
		for (String name : fileManager.classes.keySet()) {
			try {
				result.put(name, loader.loadClass(name));
			} catch (ClassNotFoundException e) {
				throw new JetTemplateException("Cannot load compiled class " + name, e);
			}
		}
		return result;
	}

	static List<String> getRuntimeClassPath() {
		Set<String> entries = new LinkedHashSet<>();
		String cp = System.getProperty("java.class.path", "");
		for (String entry : cp.split(File.pathSeparator)) {
			if (entry.isEmpty()) {
				continue;
			}
			entries.add(entry);
			if (entry.toLowerCase(Locale.ROOT).endsWith(".jar")) {
				entries.addAll(readManifestClassPath(Paths.get(entry)));
			}
		}
		return new ArrayList<>(entries);
	}

	private static List<String> readManifestClassPath(Path jar) {
		List<String> result = new ArrayList<>();
		if (Files.isRegularFile(jar) == false) {
			return result;
		}
		try (JarFile jarFile = new JarFile(jar.toFile())) {
			Manifest manifest = jarFile.getManifest();
			if (manifest == null) {
				return result;
			}
			String manifestCp = manifest.getMainAttributes().getValue("Class-Path");
			if (manifestCp == null) {
				return result;
			}
			for (String url : manifestCp.trim().split("\\s+")) {
				if (url.isEmpty()) {
					continue;
				}
				try {
					Path p;
					if (url.startsWith("file:")) {
						p = Paths.get(URI.create(url));
					} else {
						Path parent = jar.toAbsolutePath().getParent();
						p = parent.resolve(URLDecoder.decode(url, StandardCharsets.UTF_8));
					}
					result.add(p.toString());
				} catch (Exception e) {
					// ignore entries we cannot resolve
				}
			}
		} catch (IOException e) {
			// not a readable jar
		}
		return result;
	}

	private static final class SourceFile extends SimpleJavaFileObject {

		private final String source;
		private final String className;

		SourceFile(String className, String source) {
			super(URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
			this.source = source;
			this.className = className;
		}

		@Override
		public CharSequence getCharContent(boolean ignoreEncodingErrors) {
			return source;
		}

		@Override
		public String getName() {
			String path = toUri().getPath();
			return path.substring(path.lastIndexOf('/') + 1);
		}

	}

	private static final class ClassFile extends SimpleJavaFileObject {

		private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

		ClassFile(String className) {
			super(URI.create("mem:///" + className.replace('.', '/') + Kind.CLASS.extension), Kind.CLASS);
		}

		@Override
		public OutputStream openOutputStream() {
			return bytes;
		}

	}

	private static final class MemoryFileManager extends ForwardingJavaFileManager<JavaFileManager> {

		final Map<String, ClassFile> classes = new LinkedHashMap<>();

		MemoryFileManager(JavaFileManager fileManager) {
			super(fileManager);
		}

		@Override
		public JavaFileObject getJavaFileForOutput(Location location, String className, Kind kind, FileObject sibling) {
			ClassFile file = new ClassFile(className);
			classes.put(className, file);
			return file;
		}

	}

	private static final class MemoryClassLoader extends ClassLoader {

		private final Map<String, ClassFile> classes;

		MemoryClassLoader(ClassLoader parent, Map<String, ClassFile> classes) {
			super(parent);
			this.classes = classes;
		}

		@Override
		protected Class<?> findClass(String name) throws ClassNotFoundException {
			ClassFile file = classes.get(name);
			if (file == null) {
				throw new ClassNotFoundException(name);
			}
			byte[] b = file.bytes.toByteArray();
			return defineClass(name, b, 0, b.length);
		}

	}

}
