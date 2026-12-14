package de.jlo.talendcomp.javajet;

/**
 * Implemented by the classes {@link JetTranslator} generates from a javajet template.
 */
public interface JetGenerator {

	/**
	 * @param argument in Talend Studio an {@link org.talend.designer.codegen.config.CodeGeneratorArgument}
	 * @return the generated job code
	 */
	String generate(Object argument);

}
