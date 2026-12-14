package de.jlo.talendcomp.javajet.mock;

import org.talend.core.model.components.EComponentType;
import org.talend.core.model.components.IComponent;

public class FakeComponent implements IComponent {

	private final String name;
	private String version = "1.0";
	private EComponentType componentType = EComponentType.EMF;

	public FakeComponent(String name) {
		this.name = name;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getVersion() {
		return version;
	}

	public FakeComponent setVersion(String version) {
		this.version = version;
		return this;
	}

	@Override
	public EComponentType getComponentType() {
		return componentType;
	}

	public FakeComponent setComponentType(EComponentType componentType) {
		this.componentType = componentType;
		return this;
	}

	@Override
	public String toString() {
		return name;
	}

}
