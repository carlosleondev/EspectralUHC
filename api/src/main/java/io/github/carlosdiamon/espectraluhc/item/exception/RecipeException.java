package io.github.carlosdiamon.espectraluhc.item.exception;

public class RecipeException extends RuntimeException {

	public RecipeException(final String message) {
		super(message);
	}

	public RecipeException(
		final String message,
		final Throwable cause
	) {
		super(message, cause);
	}
}
