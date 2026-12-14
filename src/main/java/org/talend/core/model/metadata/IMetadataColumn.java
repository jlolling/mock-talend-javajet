/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.metadata;

public interface IMetadataColumn {

	String getLabel();

	/**
	 * @return the Talend type id, e.g. id_String
	 */
	String getTalendType();

	/**
	 * @return the database type, e.g. VARCHAR
	 */
	String getType();

	boolean isNullable();

	boolean isKey();

	String getPattern();

	Integer getLength();

	Integer getPrecision();

	String getDefault();

	String getComment();

	String getOriginalDbColumnName();

	void setLabel(String label);

	void setTalendType(String talendType);

	void setType(String type);

	void setNullable(boolean nullable);

	void setKey(boolean key);

	void setPattern(String pattern);

	void setLength(Integer length);

	void setPrecision(Integer precision);

	void setDefault(String defaultValue);

	void setComment(String comment);

	void setOriginalDbColumnName(String originalDbColumnName);

}
