# mock-talend-javajet

Test library for Talend components: runs the javajet templates (`*_begin.javajet`, `*_main.javajet`, `*_end.javajet`, `*_finally.javajet`) in a unit test, without Talend Studio.

It contains:

- **Stubs of the Talend code generation API** under their original package names (`org.talend.core.model.process.INode`, `ElementParameterParser`, `NodeUtil`, `IMetadataTable`, `JavaTypesManager`, `CodeGeneratorArgument` ...). Only the members the templates use are included.
- **Fake implementations** (`de.jlo.talendcomp.javajet.mock`): `FakeNode`, `FakeProcess`, `FakeConnection`, `FakeMetadataTable`, `FakeMetadataColumn`, contexts. `ComponentDescriptor` reads the `<Name>_java.xml` and creates a node with all parameters at their defaults.
- **A JET translator and in-memory compiler** (`de.jlo.talendcomp.javajet`): `JetTemplate` translates a javajet file to Java, compiles it and generates the job code for a node. `JetComponent` does this for a whole component folder.

Compile errors and exceptions in the template code are reported with the template file and line, e.g. `tMyComp_begin.javajet:42: cannot find symbol`.

## Use in a component project

```xml
<dependency>
	<groupId>io.github.jlolling</groupId>
	<artifactId>mock-talend-javajet</artifactId>
	<version>1.1</version>
	<scope>test</scope>
</dependency>
```

The tests must run with a JDK (the templates are compiled with `javax.tools`). The library has no dependencies, and with `test` scope it does not get into the component.

### Check that all templates compile (here an example of the real project talendcomp_tJSONDoc)

```java
package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;

import de.jlo.talendcomp.javajet.JetComponent;
import de.jlo.talendcomp.javajet.JetTemplateException;

/**
 * Translates and compiles all javajet templates (mock-talend-javajet) and generates
 * every phase with the default settings of the component.
 * Finds errors in the template code that otherwise only show up in Talend Studio,
 * and templates reading parameters the _java.xml does not declare.
 */
public class TestTemplates {

	private static Map<String, JetComponent> components;
	private static int expectedCountComponents = 10;

	@BeforeClass
	public static void loadComponents() {
		components = JetComponent.loadAll(Paths.get("src/main/components"));
	}

	@Test
	public void testAllComponentsLoaded() {
		assertEquals(expectedCountComponents, components.size());
	}

	@Test
	public void testGenerateWithDefaults() {
		List<String> errors = new ArrayList<>();
		for (JetComponent component : components.values()) {
			for (String phase : component.getPhases()) {
				try {
					component.generate(phase, component.createNode(component.getComponentName() + "_1"));
				} catch (JetTemplateException e) {
					errors.add(component.getComponentName() + " " + phase + ": " + e.getMessage());
				}
			}
		}
		assertTrue(String.join("\n", errors), errors.isEmpty());
	}

}
```

This finds errors in the `<% %>` code that otherwise only show up in Studio.

### Generate the code for a job setup

```java
JetComponent comp = JetComponent.load(Paths.get("src/main/components/tJSONDocOutput"));

FakeProcess job = new FakeProcess("testjob");
FakeNode input = job.addNode(new FakeNode("tFixedFlowInput_1", "tFixedFlowInput"));
input.setSchema(new FakeMetadataTable("tFixedFlowInput_1")
		.addColumn("id", "id_Integer", false)
		.addColumn("name", "id_String"));

FakeNode node = job.addNode(comp.createNode("tJSONDocOutput_1"));  // all parameters at their defaults
node.setSchema(((FakeMetadataTable) input.getMetadataList().get(0)).copy("tJSONDocOutput_1"));
node.setParam("JSON_DOCUMENT", "tJSONDocOpen_1");                  // COMPONENT_LIST: unique name
node.setParam("PARENT_JSON_PATH", "\"$.items\"");                   // TEXT: Java expression, with quotes
node.setParam("DIE_IF_PARENT_NOT_EXISTS", true);                    // CHECK
node.setSchemaTableValue("COLUMN_CONFIG", "name", "OMIT_ATTRIBUTE_IF_NULL", "true");
FakeConnection.connect(input, node, "row1");

String begin = comp.generate(JetComponent.BEGIN, node);
String main = comp.generate(JetComponent.MAIN, node);
String end = comp.generate(JetComponent.END, node);
```

The generated code can be checked with assertions. Or it can be compiled and run with `JavaSourceCompiler` in a frame class that provides `globalMap`, the `rowXStruct` classes and the loop around `main`.

## Parameter values

The values are what `ElementParameterParser.getValue` returns in Studio:

| Field | Value |
|---|---|
| TEXT, FILE, MEMO_*, PASSWORD | the text as entered, a Java expression (a String literal includes its quotes) |
| CHECK | `"true"` / `"false"` (`setParam` also accepts a Boolean) |
| CLOSED_LIST | the VALUE of the item (not its NAME), also in the columns of a TABLE |
| COMPONENT_LIST | the unique name of the component |
| TABLE | `List<Map<String, String>>` via `getObjectValue` |

Defaults from the descriptor: the `DEFAULT` element (the first without `IF`), CHECK without default is `false`, CLOSED_LIST gets the `VALUE` of the item whose `NAME` is in `ITEMS/@DEFAULT`, and is empty without a default. A TABLE with `BASED_ON_SCHEMA="true"` gets one row per column of the node's first schema: key `SCHEMA_COLUMN` is the column label, the other keys get the item defaults. `addTableRow` and `setSchemaTableValue` change table values.

Every node has the standard parameters `UNIQUE_NAME`, `LABEL`, `ACTIVATE`, `TSTATCATCHER_STATS`, `PARALLELIZE` and `CONNECTION_FORMAT`. The process has `LOG4J_ACTIVATE` (default `false`, `FakeProcess.setLog4jEnabled(true)`).

### Strict nodes

Nodes created from the descriptor are strict: reading or setting a parameter that the `_java.xml` does not declare throws an `UnknownParameterException`. In Studio such a read silently returns `null`, which usually hides a typo or a removed parameter. `node.setStrict(false)` switches to the Studio behaviour.

## Limits

- The stubs follow how the templates use the Talend API. They are not a copy of it. A template that calls a Talend method not contained here does not compile; add the method to the stub (and the fake).
- `<%@ include %>` is not supported (no component in the workspace uses it).
- Studio puts the code of all components of a subjob into one method and generates the row structs (`row1Struct`). A test that runs the generated code has to provide this frame itself.
- `IConnectionCategory` constants and `EConnectionType` categories are bit masks of their own; their values are not those of Talend, only the relations are.

## Changes

- **1.1:** CLOSED_LIST parameters and list columns of tables default to the `VALUE` of the item, as in Studio. Version 1.0 used the `NAME`. A list without `DEFAULT` is empty instead of using the first item.

## Build and release

```bash
mvn clean install              # build, test, install into ~/.m2
mvn clean deploy -Prelease     # sign (GPG) and publish to Maven Central
```

Java 17 (`<release>17</release>`), no runtime dependencies, JUnit 4 for the own tests. The profile `release` needs the Central Portal token of the account owning `io.github.jlolling` as server `central-jlolling` in `~/.m2/settings.xml` (verified namespace).
