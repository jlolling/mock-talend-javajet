package de.jlo.talendcomp.javajet.mock;

/**
 * A template reads a parameter that the component does not declare.
 */
public class UnknownParameterException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public UnknownParameterException(String message) {
		super(message);
	}

}
