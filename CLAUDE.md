# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Test library (no Talend component): runs the javajet templates of the component projects in unit tests without Talend Studio. Usage and behaviour are described in `README.md`.

## Build

```bash
mvn clean install                      # test and put the jar into ~/.m2 (the component projects use it with scope test)
mvn clean deploy -Prelease             # sign and publish to Maven Central (groupId io.github.jlolling)
mvn test -Dtest=SomeTest#someMethod   # single test class or method
```

Java 17 (`<release>17</release>`), no runtime dependencies, no cimt maven plugin.

## Structure

- `src/main/java/org/talend/...`: stubs of the Talend Studio code generation API under the original package names. They contain only what the templates of the workspace use. A missing method is added to the interface/class here and implemented in the matching fake.
- `src/main/java/de/jlo/talendcomp/javajet/mock`: fake implementations (`FakeNode`, `FakeProcess`, `FakeConnection`, `FakeMetadataTable`, `FakeMetadataColumn`, contexts) and `ComponentDescriptor` (reads `<Name>_java.xml`, creates strict nodes with default values).
- `src/main/java/de/jlo/talendcomp/javajet`: `JetTranslator` (javajet to Java, with template line mapping), `JavaSourceCompiler` (javax.tools, in memory, resolves Surefire's manifest-only class path), `JetTemplate` (one template), `JetComponent` (a component folder, `loadAll` for `src/main/components`).
- `src/test/resources/components/tSample`: sample component for the own tests.

## Rules

- Parameter values follow what Studio's `ElementParameterParser.getValue` returns (see the table in `README.md`). Keep the README in sync when this changes.
- A change of the stubs must keep all templates of the workspace compiling: check with `JetComponent.loadAll(<project>/src/main/components)` for every `talendcomp_*` project.
- Bump the version in `pom.xml` for a release; the component projects reference it in their test dependency.
