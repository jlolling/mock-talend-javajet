package de.jlo.talendcomp.javajet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;
import org.talend.core.model.process.ElementParameterParser;
import org.talend.core.model.process.EConnectionType;
import org.talend.core.model.process.IConnectionCategory;
import org.talend.core.model.utils.NodeUtil;

import de.jlo.talendcomp.javajet.mock.ComponentDescriptor;
import de.jlo.talendcomp.javajet.mock.FakeConnection;
import de.jlo.talendcomp.javajet.mock.FakeMetadataTable;
import de.jlo.talendcomp.javajet.mock.FakeNode;
import de.jlo.talendcomp.javajet.mock.FakeProcess;
import de.jlo.talendcomp.javajet.mock.UnknownParameterException;

public class TestJetComponent {

	private static JetComponent component;

	@BeforeClass
	public static void loadComponent() {
		Path folder = Paths.get("src/test/resources/components/tSample");
		component = JetComponent.load(folder);
	}

	private FakeNode createWiredNode(FakeProcess job) {
		FakeNode input = job.addNode(new FakeNode("tInput_1", "tInput"));
		input.setSchema(new FakeMetadataTable("tInput_1")
				.addColumn("id", "id_Integer", false)
				.addColumn("name", "id_String")
				.addColumn("created", "id_Date"));
		FakeNode node = job.addNode(component.createNode("tSample_1"));
		node.setSchema(((FakeMetadataTable) input.getMetadataList().get(0)).copy("tSample_1"));
		FakeConnection.connect(input, node, "row1");
		return node;
	}

	@Test
	public void testPhases() {
		assertEquals(Arrays.asList("begin", "main"), component.getPhases());
		assertEquals("", component.generate(JetComponent.END, component.createNode("tSample_1")));
	}

	@Test
	public void testDefaults() {
		FakeNode node = component.createNode("tSample_1");
		assertEquals("\"/tmp/test.txt\"", ElementParameterParser.getValue(node, "__FILE_NAME__"));
		assertEquals("append", ElementParameterParser.getValue(node, "__MODE__"));
		assertEquals("", ElementParameterParser.getValue(node, "__FORMAT__"));
		assertEquals("true", ElementParameterParser.getValue(node, "__DIE_ON_ERROR__"));
		assertEquals("false", ElementParameterParser.getValue(node, "__TRIM__"));
		assertEquals("1024", ElementParameterParser.getValue(node, "__BUFFER_SIZE__"));
		assertEquals("tSample_1", ElementParameterParser.getValue(node, "__UNIQUE_NAME__"));
		assertEquals("false", ElementParameterParser.getValue(node.getProcess(), "__LOG4J_ACTIVATE__"));
		assertTrue(((List<?>) ElementParameterParser.getObjectValue(node, "__EXTRA__")).isEmpty());
	}

	@Test(expected = UnknownParameterException.class)
	public void testUnknownParameterStrict() {
		ElementParameterParser.getValue(component.createNode("tSample_1"), "__NOT_DECLARED__");
	}

	@Test
	public void testUnknownParameterNotStrict() {
		FakeNode node = component.createNode("tSample_1");
		node.setStrict(false);
		assertNull(ElementParameterParser.getValue(node, "__NOT_DECLARED__"));
	}

	@Test(expected = UnknownParameterException.class)
	public void testSetUnknownParameterStrict() {
		component.createNode("tSample_1").setParam("NOT_DECLARED", "x");
	}

	@Test
	public void testSchemaBasedTable() {
		FakeNode node = createWiredNode(new FakeProcess("job"));
		@SuppressWarnings("unchecked")
		List<Map<String, String>> rows = (List<Map<String, String>>) ElementParameterParser.getObjectValue(node, "__COLUMN_CONFIG__");
		assertEquals(3, rows.size());
		assertEquals("name", rows.get(1).get("SCHEMA_COLUMN"));
		assertEquals("true", rows.get(1).get("USE"));
		assertEquals("", rows.get(1).get("ALIAS"));
	}

	@Test
	public void testTableRowsGetItemDefaults() {
		FakeNode node = component.createNode("tSample_1");
		node.addTableRow("EXTRA", Map.of("KEY", "\"k\""));
		@SuppressWarnings("unchecked")
		List<Map<String, String>> rows = (List<Map<String, String>>) ElementParameterParser.getObjectValue(node, "__EXTRA__");
		assertEquals(1, rows.size());
		assertEquals("\"k\"", rows.get(0).get("KEY"));
		assertEquals("\"x\"", rows.get(0).get("VALUE"));
	}

	/**
	 * List columns of a table: the default is found by NAME or VALUE, the row gets the VALUE.
	 */
	@Test
	public void testTableListColumnDefaults() {
		String xml = "<COMPONENT><PARAMETERS><PARAMETER NAME=\"T\" FIELD=\"TABLE\"><ITEMS>"
				+ listColumn("BY_NAME", "DEFAULT=\"B\"")
				+ listColumn("BY_VALUE", "DEFAULT=\"b\"")
				+ listColumn("UNKNOWN", "DEFAULT=\"x\"")
				+ listColumn("WITHOUT", "")
				+ "</ITEMS></PARAMETER></PARAMETERS></COMPONENT>";
		FakeNode node = ComponentDescriptor.parse("tTable", new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)))
				.createNode("tTable_1")
				.addTableRow("T", Map.of());
		Map<String, String> row = ElementParameterParser.getTableValue(node, "__T__").get(0);
		assertEquals(Map.of("BY_NAME", "b", "BY_VALUE", "b", "UNKNOWN", "", "WITHOUT", ""), row);
	}

	private static String listColumn(String name, String defaultAttribute) {
		return "<ITEM NAME=\"" + name + "\" FIELD=\"CLOSED_LIST\"><ITEMS " + defaultAttribute + ">"
				+ "<ITEM NAME=\"A\" VALUE=\"a\"/><ITEM NAME=\"B\" VALUE=\"b\"/></ITEMS></ITEM>";
	}

	@Test
	public void testGenerateBegin() {
		FakeProcess job = new FakeProcess("job");
		FakeNode node = createWiredNode(job);
		node.setParam("MODE", "create").setParam("DIE_ON_ERROR", false);
		node.setSchemaTableValue("COLUMN_CONFIG", "name", "ALIAS", "full_name");
		node.setSchemaTableValue("COLUMN_CONFIG", "created", "USE", "false");
		String code = component.generate(JetComponent.BEGIN, node);
		String expected = "\tde.test.Writer tSample_1 = new de.test.Writer(\"/tmp/test.txt\", \"create\");\n"
				+ "\ttSample_1.setDieOnError(false);\n"
				+ "\ttSample_1.addField(\"id\"); // from row1\n"
				+ "\ttSample_1.addField(\"full_name\"); // from row1\n";
		assertEquals(expected, code);
		job.setLog4jEnabled(true);
		assertTrue(component.generate(JetComponent.BEGIN, node).contains("log.info(\"tSample_1 - start\");"));
	}

	@Test
	public void testGenerateMain() {
		FakeNode node = createWiredNode(new FakeProcess("job"));
		String code = component.generate(JetComponent.MAIN, node);
		String expected = "\tint id_tSample_1 = row1.id;\n"
				+ "\tString name_tSample_1 = row1.name;\n"
				+ "\tjava.util.Date created_tSample_1 = row1.created;\n"
				+ "\tnb_line_tSample_1++;\n";
		assertEquals(expected, code);
	}

	@Test
	public void testConnections() {
		FakeProcess job = new FakeProcess("job");
		FakeNode node = createWiredNode(job);
		FakeNode after = job.addNode(new FakeNode("tLog_1", "tLog"));
		FakeConnection.connect(node, after, "OnComponentOk1", EConnectionType.ON_COMPONENT_OK);
		assertEquals(1, NodeUtil.getIncomingConnections(node, IConnectionCategory.DATA).size());
		assertEquals(0, NodeUtil.getOutgoingConnections(node, IConnectionCategory.DATA).size());
		assertEquals(1, NodeUtil.getOutgoingConnections(node, IConnectionCategory.EXECUTION).size());
		assertEquals("row1", node.getIncomingConnections().get(0).getName());
		assertEquals("FLOW", node.getIncomingConnections().get(0).getConnectorName());
		assertEquals(3, node.getIncomingConnections().get(0).getMetadataTable().getListColumns().size());
		assertTrue(node.getSubProcessStartNode(false) == job.getNode("tInput_1"));
		assertFalse(node.isStart());
		assertTrue(NodeUtil.getNodeByUniqueName(job, "tLog_1") == after);
		assertEquals("append", ElementParameterParser.getValue(job, "tSample_1", "__MODE__"));
	}

	@Test
	public void testLoadAll() {
		Map<String, JetComponent> all = JetComponent.loadAll(Paths.get("src/test/resources/components"));
		assertEquals(1, all.size());
		assertTrue(all.containsKey("tSample"));
	}

}
