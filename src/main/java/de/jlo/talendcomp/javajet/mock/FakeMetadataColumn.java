package de.jlo.talendcomp.javajet.mock;

import org.talend.core.model.metadata.IMetadataColumn;

/**
 * A schema column. Defaults: nullable, not key.
 * The pattern is a Java expression as in Studio, e.g. <code>"\"dd-MM-yyyy\""</code>.
 * <p>
 * The setters of {@link IMetadataColumn} return nothing (as in Talend),
 * the fluent methods without "set" return the column:
 * <pre>
 * new FakeMetadataColumn("id", "id_Integer").nullable(false).key(true)
 * </pre>
 */
public class FakeMetadataColumn implements IMetadataColumn {

	private String label;
	private String talendType;
	private String type;
	private boolean nullable = true;
	private boolean key = false;
	private String pattern;
	private Integer length;
	private Integer precision;
	private String defaultValue;
	private String comment;
	private String originalDbColumnName;

	/**
	 * @param label column name
	 * @param talendType Talend type id, e.g. id_String (see {@link org.talend.core.model.metadata.types.JavaTypesManager})
	 */
	public FakeMetadataColumn(String label, String talendType) {
		this.label = label;
		this.talendType = talendType;
		this.originalDbColumnName = label;
	}

	@Override
	public String getLabel() {
		return label;
	}

	@Override
	public void setLabel(String label) {
		this.label = label;
	}

	@Override
	public String getTalendType() {
		return talendType;
	}

	@Override
	public void setTalendType(String talendType) {
		this.talendType = talendType;
	}

	@Override
	public String getType() {
		return type;
	}

	@Override
	public void setType(String type) {
		this.type = type;
	}

	public FakeMetadataColumn type(String type) {
		setType(type);
		return this;
	}

	@Override
	public boolean isNullable() {
		return nullable;
	}

	@Override
	public void setNullable(boolean nullable) {
		this.nullable = nullable;
	}

	public FakeMetadataColumn nullable(boolean nullable) {
		setNullable(nullable);
		return this;
	}

	@Override
	public boolean isKey() {
		return key;
	}

	@Override
	public void setKey(boolean key) {
		this.key = key;
	}

	public FakeMetadataColumn key(boolean key) {
		setKey(key);
		return this;
	}

	@Override
	public String getPattern() {
		return pattern;
	}

	@Override
	public void setPattern(String pattern) {
		this.pattern = pattern;
	}

	public FakeMetadataColumn pattern(String pattern) {
		setPattern(pattern);
		return this;
	}

	@Override
	public Integer getLength() {
		return length;
	}

	@Override
	public void setLength(Integer length) {
		this.length = length;
	}

	public FakeMetadataColumn length(Integer length) {
		setLength(length);
		return this;
	}

	@Override
	public Integer getPrecision() {
		return precision;
	}

	@Override
	public void setPrecision(Integer precision) {
		this.precision = precision;
	}

	public FakeMetadataColumn precision(Integer precision) {
		setPrecision(precision);
		return this;
	}

	@Override
	public String getDefault() {
		return defaultValue;
	}

	@Override
	public void setDefault(String defaultValue) {
		this.defaultValue = defaultValue;
	}

	public FakeMetadataColumn defaultValue(String defaultValue) {
		setDefault(defaultValue);
		return this;
	}

	@Override
	public String getComment() {
		return comment;
	}

	@Override
	public void setComment(String comment) {
		this.comment = comment;
	}

	public FakeMetadataColumn comment(String comment) {
		setComment(comment);
		return this;
	}

	@Override
	public String getOriginalDbColumnName() {
		return originalDbColumnName;
	}

	@Override
	public void setOriginalDbColumnName(String originalDbColumnName) {
		this.originalDbColumnName = originalDbColumnName;
	}

	public FakeMetadataColumn originalDbColumnName(String originalDbColumnName) {
		setOriginalDbColumnName(originalDbColumnName);
		return this;
	}

	@Override
	public String toString() {
		return label + ":" + talendType + (nullable ? "" : " not null");
	}

}
