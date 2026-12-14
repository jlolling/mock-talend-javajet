/*
 * Stub of the Talend Studio code generation API for testing javajet templates.
 * Only the members the templates use are contained.
 */
package org.talend.core.model.utils;

import java.util.ArrayList;
import java.util.List;

import org.talend.core.model.process.IConnection;
import org.talend.core.model.process.INode;
import org.talend.core.model.process.IProcess;

public class NodeUtil {

	private NodeUtil() {}

	/**
	 * @param category a constant of {@link org.talend.core.model.process.IConnectionCategory}
	 * @return the active incoming connections having this category
	 */
	public static List<? extends IConnection> getIncomingConnections(INode node, int category) {
		return filter(node.getIncomingConnections(), category);
	}

	/**
	 * @param category a constant of {@link org.talend.core.model.process.IConnectionCategory}
	 * @return the active outgoing connections having this category
	 */
	public static List<? extends IConnection> getOutgoingConnections(INode node, int category) {
		return filter(node.getOutgoingConnections(), category);
	}

	public static List<? extends IConnection> getMainOutgoingConnections(INode node) {
		return node.getMainOutgoingConnections();
	}

	public static INode getNodeByUniqueName(IProcess process, String uniqueName) {
		if (process == null || uniqueName == null) {
			return null;
		}
		for (INode node : process.getGeneratingNodes()) {
			if (uniqueName.equals(node.getUniqueName())) {
				return node;
			}
		}
		return null;
	}

	private static List<IConnection> filter(List<? extends IConnection> connections, int category) {
		List<IConnection> result = new ArrayList<>();
		if (connections != null) {
			for (IConnection conn : connections) {
				if (conn.isActivate() && conn.getLineStyle() != null && conn.getLineStyle().hasConnectionCategory(category)) {
					result.add(conn);
				}
			}
		}
		return result;
	}

}
