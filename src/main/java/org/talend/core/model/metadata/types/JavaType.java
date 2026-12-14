/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.metadata.types;

public class JavaType {

	private final String id;
	private final String label;
	private final Class<?> nullableClass;
	private final Class<?> primitiveClass;
	private final boolean generateWithCanonicalName;
	private final boolean objectBased;

	public JavaType(String id, Class<?> nullableClass, Class<?> primitiveClass, String label,
			boolean generateWithCanonicalName, boolean objectBased) {
		this.id = id;
		this.nullableClass = nullableClass;
		this.primitiveClass = primitiveClass;
		this.label = label;
		this.generateWithCanonicalName = generateWithCanonicalName;
		this.objectBased = objectBased;
	}

	public String getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public Class<?> getNullableClass() {
		return nullableClass;
	}

	public Class<?> getPrimitiveClass() {
		return primitiveClass;
	}

	public boolean isPrimitive() {
		return primitiveClass != null;
	}

	public boolean isGenerateWithCanonicalName() {
		return generateWithCanonicalName;
	}

	public boolean isObjectBased() {
		return objectBased;
	}

	@Override
	public String toString() {
		return id;
	}

}
