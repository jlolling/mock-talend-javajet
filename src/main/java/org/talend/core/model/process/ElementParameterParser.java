/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

import java.util.List;
import java.util.Map;

/**
 * Reads the parameter values of a component, the parameter is addressed with
 * its variable name, e.g. <code>__JSON_DOCUMENT__</code>.
 * <ul>
 * <li>TEXT, FILE, MEMO_*: the text as entered (a Java expression)</li>
 * <li>CHECK: "true" or "false"</li>
 * <li>CLOSED_LIST: the VALUE of the selected item, also in the columns of a TABLE</li>
 * <li>COMPONENT_LIST: the unique name of the selected component</li>
 * <li>TABLE ({@link #getObjectValue(IElement, String)}): List&lt;Map&lt;String, String&gt;&gt;</li>
 * </ul>
 */
public class ElementParameterParser {

	private ElementParameterParser() {}

	public static String getValue(final IElement element, final String text) {
		Object value = getObjectValue(element, text);
		if (value == null) {
			return null;
		}
		return String.valueOf(value);
	}

	/**
	 * Reads a parameter of another node of the process.
	 */
	public static String getValue(final IProcess process, final String nodeUniqueName, final String text) {
		if (process == null || nodeUniqueName == null) {
			return null;
		}
		for (INode node : process.getGeneratingNodes()) {
			if (nodeUniqueName.equals(node.getUniqueName())) {
				return getValue(node, text);
			}
		}
		return null;
	}

	public static Object getObjectValue(final IElement element, final String text) {
		if (element == null || text == null) {
			return null;
		}
		IElementParameter param = element.getElementParameter(toParameterName(text));
		if (param == null) {
			return null;
		}
		return param.getValue();
	}

	public static boolean getBooleanValue(final IElement element, final String text) {
		return "true".equals(getValue(element, text));
	}

	@SuppressWarnings("unchecked")
	public static List<Map<String, String>> getTableValue(final IElement element, final String text) {
		return (List<Map<String, String>>) getObjectValue(element, text);
	}

	public static String getEncryptedValue(final IElement element, final String text) {
		return getValue(element, text);
	}

	/**
	 * @param text variable name like __NAME__
	 * @return the parameter name: NAME
	 */
	public static String toParameterName(String text) {
		String name = text.trim();
		if (name.startsWith("__") && name.endsWith("__") && name.length() > 4) {
			name = name.substring(2, name.length() - 2);
		}
		return name;
	}

}
