package de.jlo.talendcomp.javajet.mock;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.talend.core.model.process.EParameterFieldType;
import org.talend.core.model.process.IElement;
import org.talend.core.model.process.IElementParameter;

/**
 * Base of the fake elements: holds the parameters.
 * <p>
 * In strict mode reading an unknown parameter throws an {@link UnknownParameterException}.
 * Nodes created from a component descriptor are strict: a template reading a
 * parameter the descriptor does not declare has a bug.
 */
public abstract class FakeElement implements IElement {

	private final Map<String, FakeElementParameter> parameters = new LinkedHashMap<>();
	private boolean strict = false;

	@Override
	public List<? extends IElementParameter> getElementParameters() {
		return new ArrayList<>(parameters.values());
	}

	@Override
	public FakeElementParameter getElementParameter(String name) {
		FakeElementParameter param = parameters.get(name);
		if (param == null && strict) {
			throw new UnknownParameterException(this + ": parameter " + name + " does not exist");
		}
		return param;
	}

	public boolean hasParameter(String name) {
		return parameters.containsKey(name);
	}

	public FakeElementParameter addParameter(FakeElementParameter param) {
		parameters.put(param.getName(), param);
		onParameterAdded(param);
		return param;
	}

	protected void onParameterAdded(FakeElementParameter param) {
		// for sub classes
	}

	/**
	 * Sets a parameter value. A parameter that does not exist yet is created
	 * (as TABLE for a List value, CHECK for a Boolean, otherwise as TEXT).
	 * @param name parameter name without the surrounding __
	 * @param value String, Boolean or List&lt;Map&lt;String, String&gt;&gt;
	 */
	public void setParameterValue(String name, Object value) {
		FakeElementParameter param = parameters.get(name);
		if (param == null) {
			EParameterFieldType type = EParameterFieldType.TEXT;
			if (value instanceof List) {
				type = EParameterFieldType.TABLE;
			} else if (value instanceof Boolean) {
				type = EParameterFieldType.CHECK;
			}
			addParameter(new FakeElementParameter(name, type, value));
		} else {
			param.setValue(value);
		}
	}

	public boolean isStrict() {
		return strict;
	}

	public void setStrict(boolean strict) {
		this.strict = strict;
	}

}
