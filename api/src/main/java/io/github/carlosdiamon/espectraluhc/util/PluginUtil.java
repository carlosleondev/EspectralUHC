package io.github.carlosdiamon.espectraluhc.util;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class PluginUtil {

	public static String formatTime(final long totalSeconds) {
		if (totalSeconds < 0) {
			return "00:00";
		}

		final var hours = totalSeconds / 3600;
		final var minutes = (totalSeconds % 3600) / 60;
		final var seconds = totalSeconds % 60;

		if (minutes == 0) {
			return "%02d".formatted(seconds);
		} else if (hours == 0) {
			return "%02d:%02d".formatted(minutes, seconds);
		} else {
			return "%02d:%02d:%02d".formatted(hours, minutes, seconds);
		}
	}

	public static @NotNull Sound parseSound(
		@NonNull final Key name,
		final float volume,
		final float pitch
	) {
		return Sound.sound(name, Sound.Source.AMBIENT, volume, pitch);
	}

	public static @NotNull UUID dasheUUID(@NotNull final String uuid) {
		return UUID.fromString(uuid.replaceFirst(
			"(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)",
			"$1-$2-$3-$4-$5"
		));
	}
}
