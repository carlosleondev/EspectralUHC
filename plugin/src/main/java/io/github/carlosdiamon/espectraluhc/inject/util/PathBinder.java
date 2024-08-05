package io.github.carlosdiamon.espectraluhc.inject.util;

import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Module;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class PathBinder {

	private final Map<String, Path> paths;

	private PathBinder() {
		this.paths = new HashMap<>();
	}

	public @NotNull PathBinder bind(final String name, final Path path) {
		paths.put(name, path);
		return this;
	}

	public static PathBinder create() {
		return new PathBinder();
	}

	public @NotNull Module build() {
		return build -> paths.forEach((name, path) -> {
			build.bind(Path.class)
			     .named(name)
			     .toInstance(path);
		});
	}
}
