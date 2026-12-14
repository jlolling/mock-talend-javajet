package de.jlo.talendcomp.javajet;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.talend.core.model.metadata.types.JavaTypesManager;

public class TestJavaTypesManager {

	@Test
	public void testTypeToGenerate() {
		assertEquals("int", JavaTypesManager.getTypeToGenerate("id_Integer", false));
		assertEquals("Integer", JavaTypesManager.getTypeToGenerate("id_Integer", true));
		assertEquals("String", JavaTypesManager.getTypeToGenerate("id_String", false));
		assertEquals("java.util.Date", JavaTypesManager.getTypeToGenerate("id_Date", false));
		assertEquals("BigDecimal", JavaTypesManager.getTypeToGenerate("id_BigDecimal", true));
		assertEquals("byte[]", JavaTypesManager.getTypeToGenerate("id_byte[]", true));
		assertEquals("java.util.List", JavaTypesManager.getTypeToGenerate("id_List", true));
		assertEquals("routines.system.Document", JavaTypesManager.getTypeToGenerate("id_Document", true));
		assertEquals("java.lang.Long", JavaTypesManager.getJavaTypeFromId("id_Long").getNullableClass().getName());
		assertEquals("0", JavaTypesManager.getDefaultValueFromJavaType("int"));
		assertEquals("null", JavaTypesManager.getDefaultValueFromJavaType("Integer"));
	}

}
