/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.metadata.types;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The Talend types and the Java types generated for them.
 */
public class JavaTypesManager {

	public static final JavaType BOOLEAN = new JavaType("id_Boolean", Boolean.class, boolean.class, "Boolean", false, false);
	public static final JavaType BYTE = new JavaType("id_Byte", Byte.class, byte.class, "Byte", false, false);
	public static final JavaType BYTE_ARRAY = new JavaType("id_byte[]", byte[].class, null, "byte[]", false, false);
	public static final JavaType CHARACTER = new JavaType("id_Character", Character.class, char.class, "Character", false, false);
	public static final JavaType DATE = new JavaType("id_Date", java.util.Date.class, null, "Date", true, false);
	public static final JavaType DOUBLE = new JavaType("id_Double", Double.class, double.class, "Double", false, false);
	public static final JavaType FLOAT = new JavaType("id_Float", Float.class, float.class, "Float", false, false);
	public static final JavaType BIGDECIMAL = new JavaType("id_BigDecimal", java.math.BigDecimal.class, null, "BigDecimal", false, false);
	public static final JavaType INTEGER = new JavaType("id_Integer", Integer.class, int.class, "Integer", false, false);
	public static final JavaType LONG = new JavaType("id_Long", Long.class, long.class, "Long", false, false);
	public static final JavaType SHORT = new JavaType("id_Short", Short.class, short.class, "Short", false, false);
	public static final JavaType STRING = new JavaType("id_String", String.class, null, "String", false, false);
	public static final JavaType OBJECT = new JavaType("id_Object", Object.class, null, "Object", false, true);
	public static final JavaType LIST = new JavaType("id_List", java.util.List.class, null, "List", true, true);
	/** the real type is routines.system.Document which is not on the class path here */
	public static final JavaType DOCUMENT = new JavaType("id_Document", Object.class, null, "Document", false, true);
	/** the real type is routines.system.Dynamic which is not on the class path here */
	public static final JavaType DYNAMIC = new JavaType("id_Dynamic", Object.class, null, "Dynamic", false, true);

	private static final Map<String, JavaType> TYPES = new LinkedHashMap<>();
	private static final Map<String, String> GENERATED_NAMES = new LinkedHashMap<>();

	static {
		for (JavaType t : new JavaType[] { BOOLEAN, BYTE, BYTE_ARRAY, CHARACTER, DATE, DOUBLE, FLOAT, BIGDECIMAL,
				INTEGER, LONG, SHORT, STRING, OBJECT, LIST, DOCUMENT, DYNAMIC }) {
			TYPES.put(t.getId(), t);
		}
		GENERATED_NAMES.put(DOCUMENT.getId(), "routines.system.Document");
		GENERATED_NAMES.put(DYNAMIC.getId(), "routines.system.Dynamic");
	}

	private JavaTypesManager() {}

	public static JavaType[] getJavaTypes() {
		return TYPES.values().toArray(new JavaType[0]);
	}

	/**
	 * @param id Talend type id, e.g. id_String
	 * @return the type or null if the id is unknown
	 */
	public static JavaType getJavaTypeFromId(String id) {
		return TYPES.get(id);
	}

	public static JavaType getJavaTypeFromLabel(String label) {
		for (JavaType t : TYPES.values()) {
			if (t.getLabel().equals(label)) {
				return t;
			}
		}
		return null;
	}

	/**
	 * @param idType Talend type id
	 * @param nullable true: the object type (Integer), false: the primitive type if there is one (int)
	 * @return the type name as used in the generated code
	 */
	public static String getTypeToGenerate(String idType, boolean nullable) {
		JavaType type = getJavaTypeFromId(idType);
		if (type == null) {
			return null;
		}
		return getTypeToGenerate(type, nullable);
	}

	public static String getTypeToGenerate(JavaType type, boolean nullable) {
		if (type == null) {
			return null;
		}
		if (GENERATED_NAMES.containsKey(type.getId())) {
			return GENERATED_NAMES.get(type.getId());
		}
		if (nullable == false && type.getPrimitiveClass() != null) {
			return type.getPrimitiveClass().getSimpleName();
		}
		if (type.isGenerateWithCanonicalName()) {
			return type.getNullableClass().getCanonicalName();
		}
		return type.getNullableClass().getSimpleName();
	}

	public static boolean isJavaPrimitiveType(String idType, boolean nullable) {
		return isJavaPrimitiveType(getJavaTypeFromId(idType), nullable);
	}

	public static boolean isJavaPrimitiveType(JavaType type, boolean nullable) {
		return type != null && nullable == false && type.getPrimitiveClass() != null;
	}

	public static boolean isJavaPrimitiveType(String typeToGenerate) {
		for (JavaType t : TYPES.values()) {
			if (t.getPrimitiveClass() != null && t.getPrimitiveClass().getSimpleName().equals(typeToGenerate)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @param typeToGenerate e.g. int, boolean or String
	 * @return the default value as Java code: 0, false or null
	 */
	public static String getDefaultValueFromJavaType(String typeToGenerate) {
		if (typeToGenerate == null) {
			return null;
		}
		switch (typeToGenerate) {
		case "boolean": return "false";
		case "char": return "' '";
		case "byte": return "(byte) 0";
		case "short": return "(short) 0";
		case "int": return "0";
		case "long": return "0l";
		case "float": return "0.0f";
		case "double": return "0.0d";
		default: return "null";
		}
	}

	public static String getDefaultValueFromJavaIdType(String idType, boolean nullable) {
		return getDefaultValueFromJavaType(getTypeToGenerate(idType, nullable));
	}

	public static boolean isNumberType(JavaType type) {
		return type == BYTE || type == SHORT || type == INTEGER || type == LONG || type == FLOAT || type == DOUBLE || type == BIGDECIMAL;
	}

	public static boolean isNumberIntType(JavaType type) {
		return type == BYTE || type == SHORT || type == INTEGER || type == LONG;
	}

}
