package de.jlo.talendcomp.javajet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import de.jlo.talendcomp.javajet.mock.FakeNode;

public class TestJetTranslator {

	private static final String HEADER = "<%@ jet imports=\"org.talend.core.model.process.INode org.talend.designer.codegen.config.CodeGeneratorArgument\" %>\n"
			+ "<% INode node = (INode) ((CodeGeneratorArgument) argument).getArgument(); String cid = node.getUniqueName(); %>\n";

	private String generate(String body) {
		return JetTemplate.compile("tTest_begin.javajet", HEADER + body).generate(new FakeNode("tTest_1", "tTest"));
	}

	@Test
	public void testExpressionAndText() {
		assertEquals("\tString x_tTest_1 = \"a\\\"b\";\n", generate("\tString x_<%=cid%> = \"a\\\"b\";\n"));
	}

	@Test
	public void testScriptletLinesProduceNoOutput() {
		String body = "<% for (int i = 0; i < 2; i++) { %>\n"
				+ "\tint v<%=i%> = <%=i%>;\n"
				+ "  <% } %>  \n"
				+ "end\n";
		assertEquals("\tint v0 = 0;\n\tint v1 = 1;\nend\n", generate(body));
	}

	@Test
	public void testInlineScriptletKeepsLine() {
		assertEquals("a b\n", generate("a <% if (true) { %>b<% } %>\n"));
	}

	@Test
	public void testCompileErrorNamesTemplateLine() {
		try {
			JetTemplate.compile("tTest_main.javajet", HEADER + "text\n<% int x = undefinedVar; %>\n");
			fail("compile error expected");
		} catch (JetTemplateException e) {
			assertTrue(e.getMessage(), e.getMessage().contains("tTest_main.javajet:4"));
			assertTrue(e.getMessage(), e.getMessage().contains("undefinedVar"));
		}
	}

	@Test
	public void testRuntimeErrorNamesTemplateLine() {
		JetTemplate t = JetTemplate.compile("tTest_end.javajet", HEADER + "text\n<% String s = null; %>\n<%=s.length()%>\n");
		try {
			t.generate(new FakeNode("tTest_1", "tTest"));
			fail("NullPointerException expected");
		} catch (JetTemplateException e) {
			assertTrue(e.getMessage(), e.getMessage().startsWith("tTest_end.javajet:5"));
			assertTrue(e.getCause() instanceof NullPointerException);
		}
	}

	@Test(expected = JetTemplateException.class)
	public void testMissingClose() {
		JetTemplate.compile("tTest_begin.javajet", HEADER + "<% int x = 1;\n");
	}

	@Test
	public void testEscapedMarks() {
		assertEquals("<% x %>\n", generate("<\\% x %\\>\n"));
	}

}
