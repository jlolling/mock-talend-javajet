/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

public interface IContextParameter {

	String getName();

	/**
	 * @return the Talend type id, e.g. id_String
	 */
	String getType();

	String getValue();

	String getComment();

	String getPrompt();

	boolean isPromptNeeded();

	String[] getValueList();

	IContext getContext();

}
