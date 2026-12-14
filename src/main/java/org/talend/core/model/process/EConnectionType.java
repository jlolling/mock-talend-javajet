/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

import static org.talend.core.model.process.IConnectionCategory.*;

public enum EConnectionType {

	FLOW_MAIN("FLOW", MAIN | DATA | FLOW | UNIQUE_NAME | CUSTOM_NAME),
	FLOW_REF("REF", DATA | FLOW | USE_HASH | UNIQUE_NAME | CUSTOM_NAME),
	FLOW_MERGE("MERGE", MAIN | DATA | FLOW | MERGE | UNIQUE_NAME | CUSTOM_NAME),
	REJECT("REJECT", MAIN | DATA | FLOW | UNIQUE_NAME | CUSTOM_NAME),
	FILTER("FILTER", MAIN | DATA | FLOW | UNIQUE_NAME | CUSTOM_NAME),
	ITERATE("ITERATE", MAIN | EXECUTION | USE_ITERATE),
	ON_SUBJOB_OK("SUBJOB_OK", EXECUTION | DEPENDENCY | CONDITION),
	ON_SUBJOB_ERROR("SUBJOB_ERROR", EXECUTION | DEPENDENCY | CONDITION),
	ON_COMPONENT_OK("COMPONENT_OK", EXECUTION | DEPENDENCY | CONDITION),
	ON_COMPONENT_ERROR("COMPONENT_ERROR", EXECUTION | DEPENDENCY | CONDITION),
	RUN_IF("RUN_IF", EXECUTION | DEPENDENCY | CONDITION),
	SYNCHRONIZE("SYNCHRONIZE", EXECUTION),
	PARALLELIZE("PARALLELIZE", EXECUTION),
	TABLE("TABLE", DATA | UNIQUE_NAME | CUSTOM_NAME);

	private final String name;
	private final int category;

	EConnectionType(String name, int category) {
		this.name = name;
		this.category = category;
	}

	public String getName() {
		return name;
	}

	public String getDefaultLinkName() {
		return name;
	}

	public int getCategory() {
		return category;
	}

	public boolean hasConnectionCategory(int category) {
		return (this.category & category) != 0;
	}

	public static EConnectionType getTypeFromName(String name) {
		for (EConnectionType t : values()) {
			if (t.name.equals(name) || t.name().equals(name)) {
				return t;
			}
		}
		return null;
	}

}
