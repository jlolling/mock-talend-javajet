package de.jlo.talendcomp.javajet.mock;

import java.util.ArrayList;
import java.util.List;

import org.talend.core.model.process.IContext;
import org.talend.core.model.process.IContextManager;

public class FakeContextManager implements IContextManager {

	private final List<IContext> contexts = new ArrayList<>();
	private FakeContext defaultContext;

	public FakeContextManager() {
		defaultContext = new FakeContext("Default");
		contexts.add(defaultContext);
	}

	@Override
	public FakeContext getDefaultContext() {
		return defaultContext;
	}

	public FakeContextManager setDefaultContext(FakeContext context) {
		if (contexts.contains(context) == false) {
			contexts.add(context);
		}
		this.defaultContext = context;
		return this;
	}

	public FakeContext addContext(String name) {
		FakeContext context = new FakeContext(name);
		contexts.add(context);
		return context;
	}

	@Override
	public List<IContext> getListContext() {
		return contexts;
	}

	@Override
	public IContext getContext(String name) {
		for (IContext c : contexts) {
			if (c.getName().equals(name)) {
				return c;
			}
		}
		return null;
	}

}
