package de.jlo.talendcomp.javajet.mock;

import java.util.ArrayList;
import java.util.List;

import org.talend.core.model.process.IContext;
import org.talend.core.model.process.IContextParameter;

public class FakeContext implements IContext {

	private final String name;
	private final List<IContextParameter> parameters = new ArrayList<>();

	public FakeContext(String name) {
		this.name = name;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public List<IContextParameter> getContextParameterList() {
		return parameters;
	}

	@Override
	public IContextParameter getContextParameter(String parameterName) {
		for (IContextParameter p : parameters) {
			if (p.getName().equals(parameterName)) {
				return p;
			}
		}
		return null;
	}

	/**
	 * @param type Talend type id, e.g. id_String
	 */
	public FakeContextParameter addParameter(String name, String type, String value) {
		FakeContextParameter p = new FakeContextParameter(this, name, type, value);
		parameters.add(p);
		return p;
	}

	@Override
	public String toString() {
		return name;
	}

}
