package io.github.carlosdiamon.espectraluhc.persistance.exception;

public class CodecException extends RuntimeException {

	public CodecException(final String message) {
		super(message);
	}

	public CodecException(
		final String message,
		final Throwable cause
	) {
		super(message, cause);
	}

}
