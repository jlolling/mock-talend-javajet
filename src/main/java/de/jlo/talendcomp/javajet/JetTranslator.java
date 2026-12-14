package de.jlo.talendcomp.javajet;

import java.util.ArrayList;
import java.util.List;

/**
 * Translates a javajet template into Java source code, like the JET compiler
 * of Talend Studio does.
 * <ul>
 * <li><code>&lt;%@ jet imports="a.B c.D" %&gt;</code> becomes import statements</li>
 * <li><code>&lt;% code %&gt;</code> is taken over unchanged</li>
 * <li><code>&lt;%= expression %&gt;</code> becomes <code>stringBuffer.append(expression);</code></li>
 * <li>all other text becomes <code>stringBuffer.append("text");</code></li>
 * </ul>
 * A line that contains only a scriptlet or directive (besides white space)
 * produces no output, as in JET.
 * <p>
 * The generated class implements {@link JetGenerator}. The template code sees the
 * variables <code>argument</code>, <code>stringBuffer</code> and <code>NL</code>.
 */
public class JetTranslator {

	private static final int MAX_LITERAL_LENGTH = 8000;

	private enum Kind { TEXT, SCRIPTLET, EXPRESSION, DIRECTIVE }

	private static final class Part {
		final Kind kind;
		final String content;
		final int line; // 1-based line of the start of the part in the template
		Part(Kind kind, String content, int line) {
			this.kind = kind;
			this.content = content;
			this.line = line;
		}
	}

	private final String templateName;
	private final String template;
	private final List<String> imports = new ArrayList<>();
	/** template line for every line of the generated source (index = source line - 1) */
	private final List<Integer> lineMap = new ArrayList<>();
	private StringBuilder source;

	public JetTranslator(String templateName, String template) {
		if (template == null) {
			throw new IllegalArgumentException("template cannot be null");
		}
		this.templateName = templateName;
		// unify line breaks
		this.template = template.replace("\r\n", "\n").replace('\r', '\n');
	}

	/**
	 * @param packageName package of the generated class, can be null
	 * @param className simple name of the generated class
	 * @return Java source code of a class implementing {@link JetGenerator}
	 */
	public String translate(String packageName, String className) {
		List<Part> parts = trimScriptletLines(parse());
		source = new StringBuilder();
		lineMap.clear();
		if (packageName != null && packageName.isEmpty() == false) {
			appendLine("package " + packageName + ";", 0);
		}
		for (String imp : imports) {
			appendLine("import " + imp + ";", 0);
		}
		appendLine("@SuppressWarnings(\"all\")", 0);
		appendLine("public class " + className + " implements " + JetGenerator.class.getName() + " {", 0);
		appendLine("  protected final String NL = \"\\n\";", 0);
		appendLine("  public String generate(Object argument) {", 0);
		appendLine("    final StringBuffer stringBuffer = new StringBuffer();", 0);
		for (Part part : parts) {
			switch (part.kind) {
			case TEXT:
				appendText(part);
				break;
			case EXPRESSION:
				appendCode("stringBuffer.append(" + part.content + ");", part.line);
				break;
			case SCRIPTLET:
				appendCode(part.content, part.line);
				break;
			default:
				break;
			}
		}
		appendLine("    return stringBuffer.toString();", 0);
		appendLine("  }", 0);
		appendLine("}", 0);
		return source.toString();
	}

	/**
	 * @param sourceLine 1-based line in the generated source
	 * @return 1-based line in the template or 0 if the line belongs to the class frame
	 */
	public int getTemplateLine(long sourceLine) {
		int index = (int) sourceLine - 1;
		if (index >= 0 && index < lineMap.size()) {
			return lineMap.get(index);
		}
		return 0;
	}

	public List<String> getImports() {
		return imports;
	}

	public String getTemplateName() {
		return templateName;
	}

	private void appendLine(String line, int templateLine) {
		source.append(line).append('\n');
		lineMap.add(templateLine);
	}

	private void appendCode(String code, int templateLine) {
		String[] lines = code.split("\n", -1);
		for (int i = 0; i < lines.length; i++) {
			appendLine(lines[i], templateLine + i);
		}
	}

	private void appendText(Part part) {
		String text = part.content;
		if (text.isEmpty()) {
			return;
		}
		// one append per template line keeps the line mapping and the literals small
		int line = part.line;
		int start = 0;
		while (start < text.length()) {
			int end = text.indexOf('\n', start);
			end = (end == -1) ? text.length() : end + 1;
			String chunk = text.substring(start, end);
			for (int i = 0; i < chunk.length(); i += MAX_LITERAL_LENGTH) {
				String sub = chunk.substring(i, Math.min(chunk.length(), i + MAX_LITERAL_LENGTH));
				appendLine("stringBuffer.append(\"" + escape(sub) + "\");", line);
			}
			line++;
			start = end;
		}
	}

	static String escape(String text) {
		StringBuilder sb = new StringBuilder(text.length() + 16);
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			switch (c) {
			case '\\': sb.append("\\\\"); break;
			case '"': sb.append("\\\""); break;
			case '\n': sb.append("\\n"); break;
			case '\t': sb.append("\\t"); break;
			case '\r': sb.append("\\r"); break;
			default:
				if (c < 0x20) {
					sb.append(String.format("\\u%04x", (int) c));
				} else {
					sb.append(c);
				}
			}
		}
		return sb.toString();
	}

	private List<Part> parse() {
		List<Part> parts = new ArrayList<>();
		imports.clear();
		int pos = 0;
		int line = 1;
		int length = template.length();
		while (pos < length) {
			int open = template.indexOf("<%", pos);
			if (open == -1) {
				parts.add(new Part(Kind.TEXT, unescapeText(template.substring(pos)), line));
				break;
			}
			if (open > pos) {
				String text = template.substring(pos, open);
				parts.add(new Part(Kind.TEXT, unescapeText(text), line));
				line += countLines(text);
			}
			int close = template.indexOf("%>", open + 2); // like JET: the first %> closes, even inside a Java string
			if (close == -1) {
				throw new JetTemplateException(templateName + ":" + line + ": missing %> for <% opened here");
			}
			String inner = template.substring(open + 2, close);
			Kind kind;
			String content;
			if (inner.startsWith("@")) {
				kind = Kind.DIRECTIVE;
				content = inner.substring(1);
				parseDirective(content, line);
			} else if (inner.startsWith("=")) {
				kind = Kind.EXPRESSION;
				content = inner.substring(1).trim();
			} else if (inner.startsWith("--") && inner.endsWith("--")) {
				kind = Kind.DIRECTIVE; // JSP style comment, produces nothing
				content = "";
			} else {
				kind = Kind.SCRIPTLET;
				content = inner;
			}
			parts.add(new Part(kind, content, line));
			line += countLines(inner);
			pos = close + 2;
		}
		return parts;
	}

	private static String unescapeText(String text) {
		return text.replace("<\\%", "<%").replace("%\\>", "%>");
	}

	private static int countLines(String text) {
		int count = 0;
		for (int i = 0; i < text.length(); i++) {
			if (text.charAt(i) == '\n') {
				count++;
			}
		}
		return count;
	}

	private void parseDirective(String content, int line) {
		String c = content.trim();
		if (c.startsWith("include")) {
			throw new JetTemplateException(templateName + ":" + line + ": <%@ include %> is not supported");
		}
		if (c.startsWith("jet") == false) {
			return;
		}
		int pos = c.indexOf("imports");
		if (pos == -1) {
			return;
		}
		int q1 = c.indexOf('"', pos);
		int q2 = q1 == -1 ? -1 : c.indexOf('"', q1 + 1);
		if (q1 == -1 || q2 == -1) {
			throw new JetTemplateException(templateName + ":" + line + ": invalid imports attribute");
		}
		for (String imp : c.substring(q1 + 1, q2).trim().split("\\s+")) {
			if (imp.isEmpty() == false && imports.contains(imp) == false) {
				imports.add(imp);
			}
		}
	}

	/**
	 * A scriptlet or directive that is the only content of its line (besides white space)
	 * removes the white space before it and the line break after it.
	 */
	private static List<Part> trimScriptletLines(List<Part> parts) {
		int n = parts.size();
		boolean[] cutTail = new boolean[n]; // remove white space after the last line break
		boolean[] cutHead = new boolean[n]; // remove white space up to and including the first line break
		for (int i = 0; i < n; i++) {
			Part part = parts.get(i);
			if (part.kind != Kind.SCRIPTLET && part.kind != Kind.DIRECTIVE) {
				continue;
			}
			Part before = i > 0 ? parts.get(i - 1) : null;
			Part after = i < n - 1 ? parts.get(i + 1) : null;
			boolean startOfLine;
			if (before == null) {
				startOfLine = true;
			} else if (before.kind == Kind.TEXT) {
				int nl = before.content.lastIndexOf('\n');
				startOfLine = before.content.substring(nl + 1).isBlank() && (nl >= 0 || i == 1);
			} else {
				startOfLine = false;
			}
			boolean endOfLine;
			if (after == null) {
				endOfLine = true;
			} else if (after.kind == Kind.TEXT) {
				int nl = after.content.indexOf('\n');
				endOfLine = (nl == -1 ? after.content : after.content.substring(0, nl)).isBlank()
						&& (nl >= 0 || i + 1 == n - 1);
			} else {
				endOfLine = false;
			}
			if (startOfLine && endOfLine) {
				if (before != null) {
					cutTail[i - 1] = true;
				}
				if (after != null) {
					cutHead[i + 1] = true;
				}
			}
		}
		List<Part> result = new ArrayList<>(n);
		for (int i = 0; i < n; i++) {
			Part part = parts.get(i);
			if (part.kind == Kind.TEXT && (cutHead[i] || cutTail[i])) {
				String text = part.content;
				int line = part.line;
				int start = 0;
				int end = text.length();
				if (cutHead[i]) {
					int nl = text.indexOf('\n');
					start = nl == -1 ? text.length() : nl + 1;
					if (nl >= 0) {
						line++;
					}
				}
				if (cutTail[i]) {
					int nl = text.lastIndexOf('\n');
					end = Math.max(start, nl + 1);
				}
				result.add(new Part(Kind.TEXT, text.substring(start, end), line));
			} else {
				result.add(part);
			}
		}
		return result;
	}

}
