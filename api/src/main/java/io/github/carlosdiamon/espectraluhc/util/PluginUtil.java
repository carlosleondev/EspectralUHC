package io.github.carlosdiamon.espectraluhc.util;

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



}
