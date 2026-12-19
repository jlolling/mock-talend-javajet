package de.jlo.talendcomp.javajet.mock;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.talend.core.model.components.IComponent;
import org.talend.core.model.metadata.IMetadataTable;
import org.talend.core.model.process.EConnectionType;
import org.talend.core.model.process.EParameterFieldType;
import org.talend.core.model.process.IConnection;
import org.talend.core.model.process.IConnectionCategory;
import org.talend.core.model.process.INode;
import org.talend.core.model.process.IProcess;

/**
 * A component in a job. Create it with {@link ComponentDescriptor#createNode(String)}
 * to get all parameters with their default values, or with the constructor for
 * a node with only the parameters you set.
 *
 * <pre>
 * FakeNode node = ComponentDescriptor.load(Paths.get("src/main/components/tMyComp"))
 *     .createNode("tMyComp_1")
 *     .setParam("FILE_NAME", "\"/tmp/test.json\"")
 *     .setParam("DIE_ON_ERROR", true)
 *     .setSchema(new FakeMetadataTable("tMyComp_1").addColumn("id", "id_Integer"));
 * </pre>
 */
public class FakeNode extends FakeElement implements INode {

	private final String uniqueName;
	private String label;
	private final FakeComponent component;
	private FakeProcess process;
	private boolean activate = true;
	private final List<IMetadataTable> metadataList = new ArrayList<>();
	private final List<IConnection> incomingConnections = new ArrayList<>();
	private final List<IConnection> outgoingConnections = new ArrayList<>();

	public FakeNode(String uniqueName, String componentName) {
		this.uniqueName = uniqueName;
		this.label = uniqueName;
		this.component = new FakeComponent(componentName);
		addParameter(new FakeElementParameter("UNIQUE_NAME", EParameterFieldType.TEXT, uniqueName));
		addParameter(new FakeElementParameter("LABEL", EParameterFieldType.TEXT, uniqueName));
		addParameter(new FakeElementParameter("ACTIVATE", EParameterFieldType.CHECK, "true"));
		addParameter(new FakeElementParameter("TSTATCATCHER_STATS", EParameterFieldType.CHECK, "false"));
		addParameter(new FakeElementParameter("PARALLELIZE", EParameterFieldType.CHECK, "false"));
		addParameter(new FakeElementParameter("CONNECTION_FORMAT", EParameterFieldType.TEXT, "row"));
	}

	@Override
	protected void onParameterAdded(FakeElementParameter param) {
		param.setOwner(this);
	}

	/**
	 * Sets a parameter value as the template gets it from ElementParameterParser.
	 * @param name parameter name without the surrounding __
	 * @param value Java code for TEXT parameters (including the quotes of a String literal),
	 *   Boolean for CHECK, item VALUE for CLOSED_LIST (not checked), unique name for COMPONENT_LIST,
	 *   List&lt;Map&lt;String, String&gt;&gt; for TABLE
	 */
	public FakeNode setParam(String name, Object value) {
		if (isStrict() && hasParameter(name) == false) {
			throw new UnknownParameterException(this + ": parameter " + name + " does not exist");
		}
		setParameterValue(name, value);
		return this;
	}

	/**
	 * Adds a row to a TABLE parameter.
	 * @param row column (item) name -&gt; value
	 */
	@SuppressWarnings("unchecked")
	public FakeNode addTableRow(String paramName, Map<String, String> row) {
		FakeElementParameter param = getElementParameter(paramName);
		List<Map<String, String>> rows;
		if (param == null) {
			rows = new ArrayList<>();
			setParameterValue(paramName, rows);
		} else if (param.hasValue()) {
			rows = (List<Map<String, String>>) param.getValue();
		} else {
			rows = new ArrayList<>();
			param.setValue(rows);
		}
		Map<String, String> completed = new LinkedHashMap<>();
		if (param != null) {
			completed.putAll(param.getItems());
		}
		completed.putAll(row);
		rows.add(completed);
		return this;
	}

	/**
	 * Sets a value in the row of a schema based TABLE parameter.
	 * The rows are created from the schema first (set the schema before).
	 * @param schemaColumn label of the schema column (the row)
	 * @param item the table column
	 */
	@SuppressWarnings("unchecked")
	public FakeNode setSchemaTableValue(String paramName, String schemaColumn, String item, String value) {
		FakeElementParameter param = getElementParameter(paramName);
		if (param == null) {
			throw new UnknownParameterException(this + ": parameter " + paramName + " does not exist");
		}
		if (param.hasValue() == false) {
			param.setValue(param.createSchemaBasedRows());
		}
		for (Map<String, String> row : (List<Map<String, String>>) param.getValue()) {
			if (schemaColumn.equals(row.get(FakeElementParameter.SCHEMA_COLUMN))) {
				row.put(item, value);
				return this;
			}
		}
		throw new IllegalArgumentException(this + ": " + paramName + " has no row for schema column " + schemaColumn);
	}

	/**
	 * Sets the schema of the connector FLOW (replaces an existing one of this connector).
	 */
	public FakeNode setSchema(FakeMetadataTable table) {
		metadataList.removeIf(t -> table.getAttachedConnector().equals(t.getAttachedConnector()));
		metadataList.add(0, table);
		return this;
	}

	/**
	 * Adds a schema, e.g. for the connector REJECT.
	 */
	public FakeNode addSchema(IMetadataTable table) {
		metadataList.add(table);
		return this;
	}

	@Override
	public String getUniqueName() {
		return uniqueName;
	}

	@Override
	public String getLabel() {
		return label;
	}

	public FakeNode setLabel(String label) {
		this.label = label;
		return this;
	}

	@Override
	public String getComponentName() {
		return component.getName();
	}

	@Override
	public IComponent getComponent() {
		return component;
	}

	public FakeComponent getFakeComponent() {
		return component;
	}

	@Override
	public IProcess getProcess() {
		if (process == null) {
			new FakeProcess("testjob").addNode(this);
		}
		return process;
	}

	FakeProcess getProcessOrNull() {
		return process;
	}

	void setProcess(FakeProcess process) {
		this.process = process;
	}

	@Override
	public boolean isActivate() {
		return activate;
	}

	public FakeNode setActivate(boolean activate) {
		this.activate = activate;
		return this;
	}

	@Override
	public boolean isStart() {
		return NodeUtilHelper.hasIncoming(this, IConnectionCategory.MAIN) == false;
	}

	@Override
	public boolean isSubProcessStart() {
		return NodeUtilHelper.hasIncoming(this, IConnectionCategory.DATA) == false;
	}

	@Override
	public INode getSubProcessStartNode(boolean withConditions) {
		INode node = this;
		while (true) {
			INode source = null;
			for (IConnection conn : node.getIncomingConnections()) {
				if (conn.getLineStyle().hasConnectionCategory(IConnectionCategory.MAIN)) {
					source = conn.getSource();
					break;
				}
			}
			if (source == null) {
				return node;
			}
			node = source;
		}
	}

	@Override
	public List<IMetadataTable> getMetadataList() {
		return metadataList;
	}

	@Override
	public IMetadataTable getMetadataTable(String metaName) {
		for (IMetadataTable t : metadataList) {
			if (metaName != null && (metaName.equals(t.getTableName()) || metaName.equals(t.getLabel()))) {
				return t;
			}
		}
		return null;
	}

	@Override
	public IMetadataTable getMetadataFromConnector(String connector) {
		for (IMetadataTable t : metadataList) {
			if (connector != null && connector.equals(t.getAttachedConnector())) {
				return t;
			}
		}
		return null;
	}

	@Override
	public List<? extends IConnection> getIncomingConnections() {
		return incomingConnections;
	}

	@Override
	public List<? extends IConnection> getIncomingConnections(EConnectionType connectionType) {
		List<IConnection> result = new ArrayList<>();
		for (IConnection c : incomingConnections) {
			if (c.getLineStyle() == connectionType) {
				result.add(c);
			}
		}
		return result;
	}

	@Override
	public List<? extends IConnection> getIncomingConnections(String connectorName) {
		List<IConnection> result = new ArrayList<>();
		for (IConnection c : incomingConnections) {
			if (connectorName != null && connectorName.equals(c.getConnectorName())) {
				result.add(c);
			}
		}
		return result;
	}

	@Override
	public List<? extends IConnection> getOutgoingConnections() {
		return outgoingConnections;
	}

	@Override
	public List<? extends IConnection> getOutgoingConnections(EConnectionType connectionType) {
		List<IConnection> result = new ArrayList<>();
		for (IConnection c : outgoingConnections) {
			if (c.getLineStyle() == connectionType) {
				result.add(c);
			}
		}
		return result;
	}

	@Override
	public List<? extends IConnection> getOutgoingConnections(String connectorName) {
		List<IConnection> result = new ArrayList<>();
		for (IConnection c : outgoingConnections) {
			if (connectorName != null && connectorName.equals(c.getConnectorName())) {
				result.add(c);
			}
		}
		return result;
	}

	/**
	 * @return the outgoing connections, data connections first (in the order of their types)
	 */
	@Override
	public List<? extends IConnection> getOutgoingSortedConnections() {
		List<IConnection> result = new ArrayList<>(outgoingConnections);
		result.sort(Comparator.comparingInt(c -> c.getLineStyle().ordinal()));
		return result;
	}

	@Override
	public List<? extends IConnection> getMainOutgoingConnections() {
		List<IConnection> result = new ArrayList<>();
		for (IConnection c : outgoingConnections) {
			if (c.getLineStyle().hasConnectionCategory(IConnectionCategory.MAIN)) {
				result.add(c);
			}
		}
		return result;
	}

	void addIncomingConnection(IConnection conn) {
		incomingConnections.add(conn);
	}

	void addOutgoingConnection(IConnection conn) {
		outgoingConnections.add(conn);
	}

	@Override
	public String toString() {
		return uniqueName;
	}

	private static final class NodeUtilHelper {

		static boolean hasIncoming(INode node, int category) {
			for (IConnection conn : node.getIncomingConnections()) {
				if (conn.isActivate() && conn.getLineStyle().hasConnectionCategory(category)) {
					return true;
				}
			}
			return false;
		}

	}

}
