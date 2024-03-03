package io.github.carlosdiamon.espectraluhc.inject.util;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.slf4j.Logger;
import team.unnamed.inject.Module;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class PathBinder {

	private final Map<String, Path> paths;
	private final Logger logger;

	private PathBinder(@NonNull final Logger logger) {
		this.paths = new HashMap<>();
		this.logger = logger;
	}

	public @NonNull PathBinder bind(final String name, final Path path) {
		paths.put(name, path);
		return this;
	}

	public static @NonNull PathBinder create(@NonNull final Logger logger) {
		return new PathBinder(logger);
	}

	public @NonNull Module build() {
		return build -> paths.forEach((name, path) -> {
			loadOrCreate(path);
			build.bind(Path.class)
			     .named(name)
			     .toInstance(path);
		});
	}

	private void loadOrCreate(@NonNull final Path path) {
		if (Files.exists(path)) {
			return;
		}

		try {
			Files.createDirectories(path);
		} catch (final IOException e) {
			logger.error("Error creating directory {}, ex -> {}", path.getFileName(), e);
		}

	}
}
