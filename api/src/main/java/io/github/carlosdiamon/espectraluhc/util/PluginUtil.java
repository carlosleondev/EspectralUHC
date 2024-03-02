package io.github.carlosdiamon.espectraluhc.util;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;

public final class PluginUtil {

	public static String formatTime(final long totalSeconds) {
		if (totalSeconds < 0) {
			return "00:00";
		}

		final var hours = totalSeconds / 3600;
		final var minutes = (totalSeconds % 3600) / 60;
		final var seconds = totalSeconds % 60;

		if (hours == 0) {
			return "%02d:%02d".formatted(minutes, seconds);
		}

		return "%02d:%02d:%02d".formatted(hours, minutes, seconds);
	}

	public static @NotNull Sound parseSound(
		@NonNull final Key name,
		final float volume,
		final float pitch
	) {
		return Sound.sound(name, Sound.Source.AMBIENT, volume, pitch);
	}
}
