/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.designer.codegen.config;

/**
 * The object a javajet template gets as <code>argument</code>.
 */
public class CodeGeneratorArgument {

	private Object argument;
	private boolean statistics = false;
	private boolean trace = false;
	private boolean runInMultiThread = false;
	private String jobName = "testjob";
	private String jobVersion = "0.1";
	private String contextName = "Default";
	private String currentProjectName = "TEST";
	private String pauseTime = "0";

	public Object getArgument() {
		return argument;
	}

	public void setArgument(Object argument) {
		this.argument = argument;
	}

	public boolean isStatistics() {
		return statistics;
	}

	public void setStatistics(boolean statistics) {
		this.statistics = statistics;
	}

	public boolean isTrace() {
		return trace;
	}

	public void setTrace(boolean trace) {
		this.trace = trace;
	}

	public boolean getIsRunInMultiThread() {
		return runInMultiThread;
	}

	public void setIsRunInMultiThread(boolean runInMultiThread) {
		this.runInMultiThread = runInMultiThread;
	}

	public String getJobName() {
		return jobName;
	}

	public void setJobName(String jobName) {
		this.jobName = jobName;
	}

	public String getJobVersion() {
		return jobVersion;
	}

	public void setJobVersion(String jobVersion) {
		this.jobVersion = jobVersion;
	}

	public String getContextName() {
		return contextName;
	}

	public void setContextName(String contextName) {
		this.contextName = contextName;
	}

	public String getCurrentProjectName() {
		return currentProjectName;
	}

	public void setCurrentProjectName(String currentProjectName) {
		this.currentProjectName = currentProjectName;
	}

	public String getPauseTime() {
		return pauseTime;
	}

	public void setPauseTime(String pauseTime) {
		this.pauseTime = pauseTime;
	}

}
