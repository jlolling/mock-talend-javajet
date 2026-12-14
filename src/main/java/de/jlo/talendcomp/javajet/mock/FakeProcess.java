package de.jlo.talendcomp.javajet.mock;

import java.util.ArrayList;
import java.util.List;

import org.talend.core.model.process.EParameterFieldType;
import org.talend.core.model.process.IContextManager;
import org.talend.core.model.process.INode;
import org.talend.core.model.process.IProcess;

/**
 * The job. A node without process gets its own process when the template asks for it.
 * Job parameters (e.g. LOG4J_ACTIVATE, default false) are set with {@link #setParam(String, Object)}.
 */
public class FakeProcess extends FakeElement implements IProcess {

	private final String name;
	private String version = "0.1";
	private final List<INode> nodes = new ArrayList<>();
	private final FakeContextManager contextManager = new FakeContextManager();

	public FakeProcess(String name) {
		this.name = name;
		addParameter(new FakeElementParameter("LOG4J_ACTIVATE", EParameterFieldType.CHECK, "false"));
		addParameter(new FakeElementParameter("JOB_RUN_VM_ARGUMENTS_OPTION", EParameterFieldType.CHECK, "false"));
		addParameter(new FakeElementParameter("MULTI_THREAD_EXECATION", EParameterFieldType.CHECK, "false"));
	}

	/**
	 * Adds the node to this job (and removes it from the process it had before).
	 */
	public FakeNode addNode(FakeNode node) {
		if (nodes.contains(node) == false) {
			if (node.getProcessOrNull() != null && node.getProcessOrNull() != this) {
				node.getProcessOrNull().nodes.remove(node);
			}
			nodes.add(node);
			node.setProcess(this);
		}
		return node;
	}

	public FakeProcess setParam(String name, Object value) {
		setParameterValue(name, value);
		return this;
	}

	public FakeProcess setLog4jEnabled(boolean enabled) {
		return setParam("LOG4J_ACTIVATE", enabled);
	}

	/**
	 * Adds a parameter to the default context.
	 * @param type Talend type id, e.g. id_String
	 */
	public FakeProcess addContextParameter(String name, String type, String value) {
		contextManager.getDefaultContext().addParameter(name, type, value);
		return this;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getId() {
		return name;
	}

	@Override
	public String getVersion() {
		return version;
	}

	public FakeProcess setVersion(String version) {
		this.version = version;
		return this;
	}

	@Override
	public IContextManager getContextManager() {
		return contextManager;
	}

	public FakeContextManager getFakeContextManager() {
		return contextManager;
	}

	@Override
	public List<? extends INode> getGraphicalNodes() {
		return nodes;
	}

	@Override
	public List<? extends INode> getGeneratingNodes() {
		return nodes;
	}

	@Override
	public List<? extends INode> getNodesOfType(String componentName) {
		List<INode> result = new ArrayList<>();
		for (INode node : nodes) {
			if (node.getComponent().getName().equals(componentName)) {
				result.add(node);
			}
		}
		return result;
	}

	public FakeNode getNode(String uniqueName) {
		for (INode node : nodes) {
			if (node.getUniqueName().equals(uniqueName)) {
				return (FakeNode) node;
			}
		}
		return null;
	}

	@Override
	public String toString() {
		return name;
	}

}
