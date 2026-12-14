/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.process;

/**
 * Categories of connections, used as bit masks.
 */
public interface IConnectionCategory {

	int MAIN = 1;
	int DATA = 2;
	int FLOW = 4;
	int CONDITION = 8;
	int EXECUTION = 16;
	int DEPENDENCY = 32;
	int USE_HASH = 64;
	int UNIQUE_NAME = 128;
	int CUSTOM_NAME = 256;
	int USE_ITERATE = 512;
	int MERGE = 1024;

}
