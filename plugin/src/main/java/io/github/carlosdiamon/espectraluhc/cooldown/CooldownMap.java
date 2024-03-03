package io.github.carlosdiamon.espectraluhc.cooldown;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Map;

public interface CooldownMap<K> {

	/**
	 * Gets the cooldown for a key
	 *
	 * @param key The key to get the cooldown for
	 * @return If the key is not present, an expired cooldown is returned
	 */
	@NotNull Cooldown get(final @NotNull K key);

	/**
	 * Adds a new cooldown
	 *
	 * @param key The key to put the cooldown for
	 */
	void add(final @NotNull K key);

	void remove(final @NotNull K key);

	/**
	 * Checks if the cooldown is expired
	 *
	 * @param key The key to check
	 * @return If the cooldown is expired
	 */
	default boolean expired(final @NotNull K key) {
		return get(key).expired();
	}

	/**
	 * Checks if the cooldown is expired, if it is, it adds a new cooldown
	 *
	 * @param key The key to check
	 * @return If the cooldown is expired
	 */
	default boolean expiredAndAdd(final @NotNull K key) {
		if (expired(key)) {
			add(key);
			return true;
		}
		return false;
	}

	/**
	 * Gets the underlying map
	 *
	 * @return The map of cooldowns
	 */
	@NotNull Map<K, Cooldown> asMap();

	/**
	 * Creates a new cooldown map
	 *
	 * @param duration The duration of the cooldowns
	 * @return The cooldown map
	 */
	static <K> CooldownMap<K> create(final @NotNull Duration duration) {
		return new CooldownMapImpl<>(duration);
	}

}