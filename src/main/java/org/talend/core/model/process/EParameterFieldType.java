/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

public enum EParameterFieldType {
	TEXT,
	MEMO,
	MEMO_JAVA,
	MEMO_SQL,
	MEMO_PERL,
	MEMO_MESSAGE,
	MEMO_IMPORT,
	CHECK,
	RADIO,
	CLOSED_LIST,
	OPENED_LIST,
	COMPONENT_LIST,
	COLUMN_LIST,
	PREV_COLUMN_LIST,
	LOOKUP_COLUMN_LIST,
	CONNECTION_LIST,
	CONTEXT_PARAM_NAME_LIST,
	TABLE,
	TABLE_BY_ROW,
	SCHEMA_TYPE,
	SCHEMA_REFERENCE,
	FILE,
	DIRECTORY,
	PASSWORD,
	LABEL,
	TEXT_AREA,
	PROPERTY_TYPE,
	ENCODING_TYPE,
	DATE,
	COLOR,
	EXTERNAL,
	TECHNICAL,
	HIDDEN_TEXT;

	public String getName() {
		return name();
	}

	public static EParameterFieldType getFieldTypeByName(String name) {
		for (EParameterFieldType t : values()) {
			if (t.name().equalsIgnoreCase(name)) {
				return t;
			}
		}
		return TEXT;
	}
}
