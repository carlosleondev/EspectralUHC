package io.github.carlosdiamon.espectraluhc.cooldown;

import java.time.Duration;

import org.jetbrains.annotations.NotNull;

/**
 * A cooldown that expires after a certain amount of time
 *
 * @param millis The time in milliseconds
 */
public record Cooldown(
	long millis
) {

	/**
	 * Creates a new cooldown
	 *
	 * @param duration The duration
	 * @return The cooldown
	 */
	public static Cooldown of(final @NotNull Duration duration) {
		return new Cooldown(duration.toMillis() + System.currentTimeMillis());
	}

	/**
	 * Creates a new cooldown that is already expired
	 *
	 * @return The cooldown
	 */
	public static Cooldown empty() {
		return new Cooldown(0);
	}

	/**
	 * Checks if the cooldown is expired
	 *
	 * @return True if expired
	 */
	public boolean expired() {
		return remaining() == 0;
	}

	/**
	 * Gets the remaining time in milliseconds
	 *
	 * @return The remaining time
	 */
	public long remaining() {
		final var remaining = millis - System.currentTimeMillis();
		return remaining < 0 ? 0 : remaining;
	}

}