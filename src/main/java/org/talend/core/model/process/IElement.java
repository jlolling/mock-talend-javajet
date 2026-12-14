/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

import java.util.List;

public interface IElement {

	List<? extends IElementParameter> getElementParameters();

	IElementParameter getElementParameter(String name);

}
