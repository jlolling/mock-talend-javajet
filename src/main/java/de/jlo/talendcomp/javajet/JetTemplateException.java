package de.jlo.talendcomp.javajet;

/**
 * A javajet template cannot be translated, compiled or executed.
 */
public class JetTemplateException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public JetTemplateException(String message) {
		super(message);
	}

	public JetTemplateException(String message, Throwable cause) {
		super(message, cause);
	}

}
