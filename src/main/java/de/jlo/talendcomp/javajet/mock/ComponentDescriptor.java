package de.jlo.talendcomp.javajet.mock;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.talend.core.model.process.EParameterFieldType;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * The parameters of a component read from its descriptor <code>&lt;Name&gt;_java.xml</code>.
 * {@link #createNode(String)} creates a strict node with all parameters set to their defaults,
 * as a freshly dropped component in Studio.
 * <p>
 * Defaults: the DEFAULT element (the first without IF, otherwise the first one),
 * CHECK without default is "false", CLOSED_LIST gets the VALUE of the item named in ITEMS/@DEFAULT
 * (empty without default),
 * TABLE is empty (or one row per schema column with BASED_ON_SCHEMA="true").
 */
public class ComponentDescriptor {

	private final String componentName;
	private final List<FakeElementParameter> parameters = new ArrayList<>();

	private ComponentDescriptor(String componentName) {
		this.componentName = componentName;
	}

	/**
	 * @param path the component folder (containing &lt;Name&gt;_java.xml) or the descriptor file itself
	 */
	public static ComponentDescriptor load(Path path) {
		Path file = path;
		if (Files.isDirectory(path)) {
			file = path.resolve(path.getFileName().toString() + "_java.xml");
		}
		String fileName = file.getFileName().toString();
		if (fileName.endsWith("_java.xml") == false) {
			throw new IllegalArgumentException("Not a component descriptor (<Name>_java.xml): " + file);
		}
		String name = fileName.substring(0, fileName.length() - "_java.xml".length());
		try (InputStream in = Files.newInputStream(file)) {
			return parse(name, in);
		} catch (IOException e) {
			throw new IllegalStateException("Cannot read component descriptor " + file + ": " + e.getMessage(), e);
		}
	}

	public static ComponentDescriptor parse(String componentName, InputStream in) {
		Document doc;
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(false);
			factory.setExpandEntityReferences(false);
			factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			DocumentBuilder builder = factory.newDocumentBuilder();
			doc = builder.parse(in);
		} catch (Exception e) {
			throw new IllegalStateException("Cannot parse component descriptor of " + componentName + ": " + e.getMessage(), e);
		}
		ComponentDescriptor descriptor = new ComponentDescriptor(componentName);
		Element root = doc.getDocumentElement();
		for (String section : new String[] { "PARAMETERS", "ADVANCED_PARAMETERS" }) {
			for (Element sectionElement : children(root, section)) {
				for (Element paramElement : children(sectionElement, "PARAMETER")) {
					descriptor.parameters.add(parseParameter(paramElement));
				}
			}
		}
		return descriptor;
	}

	private static FakeElementParameter parseParameter(Element element) {
		String name = element.getAttribute("NAME");
		EParameterFieldType type = EParameterFieldType.getFieldTypeByName(element.getAttribute("FIELD"));
		Object value;
		FakeElementParameter param;
		switch (type) {
		case CHECK: {
			String def = getDefault(element);
			value = "true".equalsIgnoreCase(def != null ? def.trim() : null) ? "true" : "false";
			param = new FakeElementParameter(name, type, value);
			break;
		}
		case CLOSED_LIST:
		case RADIO: {
			param = new FakeElementParameter(name, type, null);
			Element items = first(element, "ITEMS");
			String def = null;
			if (items != null) {
				for (Element item : children(items, "ITEM")) {
					param.addItem(item.getAttribute("NAME"), item.getAttribute("VALUE"));
				}
				def = items.getAttribute("DEFAULT");
			}
			if (def == null || def.isEmpty()) {
				def = getDefault(element);
			} else if (param.getItems().containsKey(def)) {
				// DEFAULT has the NAME of the item, the parameter gets its VALUE
				def = param.getItems().get(def);
			}
			if (type == EParameterFieldType.RADIO && def == null) {
				def = "false";
			}
			param.setValue(def != null ? def : "");
			break;
		}
		case TABLE: {
			param = new FakeElementParameter(name, type, null);
			Element items = first(element, "ITEMS");
			if (items != null) {
				param.setBasedOnSchema("true".equalsIgnoreCase(items.getAttribute("BASED_ON_SCHEMA")));
				for (Element item : children(items, "ITEM")) {
					param.addItem(item.getAttribute("NAME"), getTableItemDefault(item));
				}
			}
			break;
		}
		default: {
			String def = getDefault(element);
			param = new FakeElementParameter(name, type, def != null ? def : "");
		}
		}
		return param;
	}

	private static String getTableItemDefault(Element item) {
		String field = item.getAttribute("FIELD");
		Element nested = first(item, "ITEMS");
		if (nested != null) {
			return getTableListDefault(nested);
		}
		String value = item.hasAttribute("VALUE") ? item.getAttribute("VALUE") : null;
		if ("CHECK".equalsIgnoreCase(field)) {
			return "true".equalsIgnoreCase(value) ? "true" : "false";
		}
		return value != null ? value : "";
	}

	/**
	 * A new table row in Studio gets the VALUE of the default item. DEFAULT is searched
	 * in the NAMEs and then in the VALUEs, without a match the value is empty.
	 */
	private static String getTableListDefault(Element items) {
		String def = items.getAttribute("DEFAULT");
		List<Element> list = children(items, "ITEM");
		for (String attribute : new String[] { "NAME", "VALUE" }) {
			for (Element item : list) {
				if (item.getAttribute(attribute).equals(def)) {
					return item.getAttribute("VALUE");
				}
			}
		}
		return "";
	}

	private static String getDefault(Element param) {
		List<Element> defaults = children(param, "DEFAULT");
		for (Element def : defaults) {
			if (def.hasAttribute("IF") == false && def.hasAttribute("NOT_SHOW_IF") == false) {
				return def.getTextContent();
			}
		}
		if (defaults.isEmpty() == false) {
			return defaults.get(0).getTextContent();
		}
		return null;
	}

	private static List<Element> children(Element parent, String name) {
		List<Element> result = new ArrayList<>();
		NodeList list = parent.getChildNodes();
		for (int i = 0; i < list.getLength(); i++) {
			Node n = list.item(i);
			if (n.getNodeType() == Node.ELEMENT_NODE && name.equals(n.getNodeName())) {
				result.add((Element) n);
			}
		}
		return result;
	}

	private static Element first(Element parent, String name) {
		List<Element> list = children(parent, name);
		return list.isEmpty() ? null : list.get(0);
	}

	public String getComponentName() {
		return componentName;
	}

	/**
	 * @return the declared parameters with their defaults (copies are used by the nodes)
	 */
	public List<FakeElementParameter> getParameters() {
		return parameters;
	}

	/**
	 * Creates a strict node with all declared parameters set to their defaults.
	 * Reading or setting an undeclared parameter throws an {@link UnknownParameterException}.
	 */
	public FakeNode createNode(String uniqueName) {
		FakeNode node = new FakeNode(uniqueName, componentName);
		for (FakeElementParameter p : parameters) {
			FakeElementParameter copy = new FakeElementParameter(p.getName(), p.getFieldType(), p.hasValue() ? p.getValue() : null);
			copy.setBasedOnSchema(p.isBasedOnSchema());
			copy.getItems().putAll(p.getItems());
			node.addParameter(copy);
		}
		node.setStrict(true);
		return node;
	}

}
