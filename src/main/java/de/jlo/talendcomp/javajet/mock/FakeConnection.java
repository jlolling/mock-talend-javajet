package de.jlo.talendcomp.javajet.mock;

import org.talend.core.model.metadata.IMetadataTable;
import org.talend.core.model.process.EConnectionType;
import org.talend.core.model.process.IConnection;
import org.talend.core.model.process.INode;

/**
 * A connection between two nodes. Create it with {@link #connect(FakeNode, FakeNode, String)}
 * or the other connect methods, they register it at both nodes.
 */
public class FakeConnection extends FakeElement implements IConnection {

	private final String name;
	private final EConnectionType lineStyle;
	private final String connectorName;
	private final INode source;
	private final INode target;
	private final IMetadataTable metadataTable;
	private boolean activate = true;
	private String condition;

	public FakeConnection(String name, EConnectionType lineStyle, String connectorName, INode source, INode target, IMetadataTable metadataTable) {
		this.name = name;
		this.lineStyle = lineStyle;
		this.connectorName = connectorName != null ? connectorName : lineStyle.getName();
		this.source = source;
		this.target = target;
		this.metadataTable = metadataTable;
	}

	/**
	 * Creates a main flow (row) connection. The schema is the FLOW schema of the source.
	 */
	public static FakeConnection connect(FakeNode source, FakeNode target, String name) {
		return connect(source, target, name, EConnectionType.FLOW_MAIN);
	}

	/**
	 * Creates a connection, a data connection gets the schema of the source connector
	 * (named like the connection type, e.g. FLOW or REJECT).
	 */
	public static FakeConnection connect(FakeNode source, FakeNode target, String name, EConnectionType type) {
		return connect(source, target, name, type, type.getName());
	}

	/**
	 * @param connectorName the connector of the source, e.g. FLOW, REJECT or a custom connector
	 */
	public static FakeConnection connect(FakeNode source, FakeNode target, String name, EConnectionType type, String connectorName) {
		IMetadataTable table = source.getMetadataFromConnector(connectorName);
		if (table == null && "REF".equals(connectorName) == false) {
			table = source.getMetadataFromConnector("FLOW");
		}
		FakeConnection conn = new FakeConnection(name, type, connectorName, source, target, table);
		source.addOutgoingConnection(conn);
		target.addIncomingConnection(conn);
		if (source.getProcess() != target.getProcess()) {
			((FakeProcess) source.getProcess()).addNode(target);
		}
		return conn;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getUniqueName() {
		return name;
	}

	@Override
	public String getConnectorName() {
		return connectorName;
	}

	@Override
	public EConnectionType getLineStyle() {
		return lineStyle;
	}

	@Override
	public INode getSource() {
		return source;
	}

	@Override
	public INode getTarget() {
		return target;
	}

	@Override
	public IMetadataTable getMetadataTable() {
		return metadataTable;
	}

	@Override
	public boolean isActivate() {
		return activate;
	}

	public FakeConnection setActivate(boolean activate) {
		this.activate = activate;
		return this;
	}

	@Override
	public String getCondition() {
		return condition;
	}

	public FakeConnection setCondition(String condition) {
		this.condition = condition;
		return this;
	}

	@Override
	public String toString() {
		return name;
	}

}
