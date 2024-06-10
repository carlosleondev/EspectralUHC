package io.github.carlosdiamon.espectraluhc.component;

import net.kyori.adventure.text.format.TextColor;

import java.util.Objects;
import java.util.regex.Pattern;

public record ColorHex(
	String name,
	TextColor kyori,
	String hex
) {
	private static final String HEX_REGEX = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$";

	public static ColorHex of(String name, String hexColor) {
		if (!isValidHex(hexColor)) {
			throw new IllegalArgumentException("Invalid hex color");
		}
		return new ColorHex(name, TextColor.fromCSSHexString(hexColor), hexColor);
	}

	public static boolean isValidHex(String hex) {
		if (hex == null) {
			return false;
		}
		final var pattern = Pattern.compile(HEX_REGEX);
		return pattern.matcher(hex).matches();
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		ColorHex colorHex = (ColorHex) o;
		return Objects.equals(name, colorHex.name) && Objects.equals(hex, colorHex.hex);
	}

	@Override
	public String toString() {
		return name;
	}

	@Override
	public int hashCode() {
		return Objects.hash(name, hex);
	}
}
