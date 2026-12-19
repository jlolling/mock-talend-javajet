package de.jlo.talendcomp.javajet.mock;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.talend.core.model.metadata.IMetadataColumn;
import org.talend.core.model.metadata.IMetadataTable;
import org.talend.core.model.process.EParameterFieldType;
import org.talend.core.model.process.IElementParameter;
import org.talend.core.model.process.INode;

/**
 * A parameter of a component, process or connection.
 * <p>
 * Values are stored as Studio provides them to the templates: Strings for
 * TEXT, CHECK ("true"/"false"), CLOSED_LIST (item VALUE) and COMPONENT_LIST (unique name),
 * a List&lt;Map&lt;String, String&gt;&gt; for TABLE.
 * <p>
 * A TABLE with BASED_ON_SCHEMA="true" without an explicit value gets one row per
 * schema column of its node: key SCHEMA_COLUMN is the column label, the other
 * keys carry the item defaults.
 */
public class FakeElementParameter implements IElementParameter {

	public static final String SCHEMA_COLUMN = "SCHEMA_COLUMN";

	private final String name;
	private final EParameterFieldType fieldType;
	private Object value;
	private boolean basedOnSchema = false;
	/** TABLE: column (item) name -&gt; default value; CLOSED_LIST: item NAME -&gt; item VALUE */
	private final Map<String, String> items = new LinkedHashMap<>();
	private INode owner;

	public FakeElementParameter(String name, EParameterFieldType fieldType, Object value) {
		this.name = name;
		this.fieldType = fieldType != null ? fieldType : EParameterFieldType.TEXT;
		this.value = normalize(value);
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getVariableName() {
		return "__" + name + "__";
	}

	@Override
	public EParameterFieldType getFieldType() {
		return fieldType;
	}

	@Override
	public Object getValue() {
		if (value == null && fieldType == EParameterFieldType.TABLE) {
			if (basedOnSchema) {
				return createSchemaBasedRows();
			}
			return new ArrayList<Map<String, String>>();
		}
		return value;
	}

	@Override
	public void setValue(Object value) {
		this.value = normalize(value);
	}

	/**
	 * @return true if a value was set explicitly (or by a descriptor default)
	 */
	public boolean hasValue() {
		return value != null;
	}

	@Override
	public String[] getListItemsDisplayCodeName() {
		return items.keySet().toArray(new String[0]);
	}

	@Override
	public Object[] getListItemsValue() {
		return items.values().toArray(new Object[0]);
	}

	public Map<String, String> getItems() {
		return items;
	}

	public FakeElementParameter addItem(String itemName, String itemValue) {
		items.put(itemName, itemValue);
		return this;
	}

	public boolean isBasedOnSchema() {
		return basedOnSchema;
	}

	public FakeElementParameter setBasedOnSchema(boolean basedOnSchema) {
		this.basedOnSchema = basedOnSchema;
		return this;
	}

	void setOwner(INode owner) {
		this.owner = owner;
	}

	/**
	 * Builds the rows of a schema based table from the first schema of the owner node.
	 */
	public List<Map<String, String>> createSchemaBasedRows() {
		List<Map<String, String>> rows = new ArrayList<>();
		if (owner == null || owner.getMetadataList() == null || owner.getMetadataList().isEmpty()) {
			return rows;
		}
		IMetadataTable table = owner.getMetadataList().get(0);
		for (IMetadataColumn col : table.getListColumns()) {
			Map<String, String> row = new LinkedHashMap<>();
			row.put(SCHEMA_COLUMN, col.getLabel());
			for (Map.Entry<String, String> item : items.entrySet()) {
				row.put(item.getKey(), item.getValue());
			}
			rows.add(row);
		}
		return rows;
	}

	private static Object normalize(Object value) {
		if (value instanceof Boolean) {
			return value.toString();
		}
		return value;
	}

	@Override
	public String toString() {
		return name + "=" + value;
	}

}
