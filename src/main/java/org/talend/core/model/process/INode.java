/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

import java.util.List;

import org.talend.core.model.components.IComponent;
import org.talend.core.model.metadata.IMetadataTable;

public interface INode extends IElement {

	String getUniqueName();

	String getLabel();

	String getComponentName();

	IComponent getComponent();

	IProcess getProcess();

	boolean isActivate();

	boolean isStart();

	boolean isSubProcessStart();

	INode getSubProcessStartNode(boolean withConditions);

	List<IMetadataTable> getMetadataList();

	IMetadataTable getMetadataTable(String metaName);

	IMetadataTable getMetadataFromConnector(String connector);

	List<? extends IConnection> getIncomingConnections();

	List<? extends IConnection> getIncomingConnections(EConnectionType connectionType);

	List<? extends IConnection> getIncomingConnections(String connectorName);

	List<? extends IConnection> getOutgoingConnections();

	List<? extends IConnection> getOutgoingConnections(EConnectionType connectionType);

	List<? extends IConnection> getOutgoingConnections(String connectorName);

	List<? extends IConnection> getOutgoingSortedConnections();

	List<? extends IConnection> getMainOutgoingConnections();

}
