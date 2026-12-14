/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

import org.talend.core.model.metadata.IMetadataTable;

public interface IConnection extends IElement {

	String getName();

	String getUniqueName();

	String getConnectorName();

	EConnectionType getLineStyle();

	INode getSource();

	INode getTarget();

	IMetadataTable getMetadataTable();

	boolean isActivate();

	/**
	 * @return the condition of a RUN_IF connection
	 */
	String getCondition();

}
