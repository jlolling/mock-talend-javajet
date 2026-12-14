/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

import java.util.List;

public interface IProcess extends IElement {

	String getName();

	String getId();

	String getVersion();

	IContextManager getContextManager();

	List<? extends INode> getGraphicalNodes();

	List<? extends INode> getGeneratingNodes();

	List<? extends INode> getNodesOfType(String componentName);

}
