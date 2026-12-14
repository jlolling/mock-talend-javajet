/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

public interface IElementParameter {

	String getName();

	Object getValue();

	void setValue(Object value);

	EParameterFieldType getFieldType();

	/**
	 * @return names of the columns of a TABLE or names of the items of a CLOSED_LIST
	 */
	String[] getListItemsDisplayCodeName();

	Object[] getListItemsValue();

	/**
	 * @return the name used in templates, e.g. __JSON_DOCUMENT__
	 */
	String getVariableName();

}
