package de.jlo.talendcomp.javajet.mock;

import java.util.ArrayList;
import java.util.List;

import org.talend.core.model.metadata.IMetadataColumn;
import org.talend.core.model.metadata.IMetadataTable;

/**
 * A schema. It belongs to the connector FLOW unless set otherwise.
 *
 * <pre>
 * FakeMetadataTable schema = new FakeMetadataTable("tMyComp_1")
 *     .addColumn("id", "id_Integer", false)
 *     .addColumn("name", "id_String");
 * </pre>
 */
public class FakeMetadataTable implements IMetadataTable {

	private String label;
	private String tableName;
	private String attachedConnector = "FLOW";
	private final List<IMetadataColumn> columns = new ArrayList<>();

	public FakeMetadataTable(String label) {
		this.label = label;
		this.tableName = label;
	}

	@Override
	public String getLabel() {
		return label;
	}

	public FakeMetadataTable setLabel(String label) {
		this.label = label;
		return this;
	}

	@Override
	public String getTableName() {
		return tableName;
	}

	public FakeMetadataTable setTableName(String tableName) {
		this.tableName = tableName;
		return this;
	}

	@Override
	public String getAttachedConnector() {
		return attachedConnector;
	}

	public FakeMetadataTable setAttachedConnector(String attachedConnector) {
		this.attachedConnector = attachedConnector;
		return this;
	}

	@Override
	public List<IMetadataColumn> getListColumns() {
		return columns;
	}

	@Override
	public IMetadataColumn getColumn(String columnName) {
		for (IMetadataColumn col : columns) {
			if (col.getLabel().equals(columnName)) {
				return col;
			}
		}
		return null;
	}

	/**
	 * Adds a nullable column.
	 * @param talendType Talend type id, e.g. id_String
	 */
	public FakeMetadataTable addColumn(String label, String talendType) {
		return addColumn(new FakeMetadataColumn(label, talendType));
	}

	public FakeMetadataTable addColumn(String label, String talendType, boolean nullable) {
		return addColumn(new FakeMetadataColumn(label, talendType).nullable(nullable));
	}

	public FakeMetadataTable addColumn(IMetadataColumn column) {
		columns.add(column);
		return this;
	}

	/**
	 * @return a copy with the same columns, e.g. for the schema of a connection
	 */
	public FakeMetadataTable copy(String newLabel) {
		FakeMetadataTable copy = new FakeMetadataTable(newLabel);
		copy.attachedConnector = attachedConnector;
		copy.columns.addAll(columns);
		return copy;
	}

	@Override
	public String toString() {
		return label + columns;
	}

}
