/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.metadata;

import java.util.List;

public interface IMetadataTable {

	String getLabel();

	String getTableName();

	String getAttachedConnector();

	List<IMetadataColumn> getListColumns();

	IMetadataColumn getColumn(String columnName);

}
