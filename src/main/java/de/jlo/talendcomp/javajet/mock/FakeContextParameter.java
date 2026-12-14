package de.jlo.talendcomp.javajet.mock;

import org.talend.core.model.process.IContext;
import org.talend.core.model.process.IContextParameter;

public class FakeContextParameter implements IContextParameter {

	private final IContext context;
	private final String name;
	private final String type;
	private String value;
	private String comment = "";
	private String prompt = "";
	private boolean promptNeeded = false;
	private String[] valueList = new String[0];

	public FakeContextParameter(IContext context, String name, String type, String value) {
		this.context = context;
		this.name = name;
		this.type = type;
		this.value = value;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getType() {
		return type;
	}

	@Override
	public String getValue() {
		return value;
	}

	public FakeContextParameter setValue(String value) {
		this.value = value;
		return this;
	}

	@Override
	public String getComment() {
		return comment;
	}

	public FakeContextParameter setComment(String comment) {
		this.comment = comment;
		return this;
	}

	@Override
	public String getPrompt() {
		return prompt;
	}

	public FakeContextParameter setPrompt(String prompt) {
		this.prompt = prompt;
		return this;
	}

	@Override
	public boolean isPromptNeeded() {
		return promptNeeded;
	}

	public FakeContextParameter setPromptNeeded(boolean promptNeeded) {
		this.promptNeeded = promptNeeded;
		return this;
	}

	@Override
	public String[] getValueList() {
		return valueList;
	}

	public FakeContextParameter setValueList(String... valueList) {
		this.valueList = valueList;
		return this;
	}

	@Override
	public IContext getContext() {
		return context;
	}

	@Override
	public String toString() {
		return name + "=" + value;
	}

}
