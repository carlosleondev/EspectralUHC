package io.github.carlosdiamon.espectraluhc.espectraluhc.config;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;
import org.spongepowered.configurate.loader.ConfigurationLoader;

import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

public class FileConfig
	implements Config {

	private final String configFile;
	private final Path path;
	private final HoconConfigurationLoader loader;
	private final Logger logger;

	private FileConfig(
		@NotNull final String configFile,
		@NotNull final HoconConfigurationLoader loader,
		@NotNull final Path path,
		@NotNull final Logger logger
	) {
		this.configFile = configFile;
		this.path = path;
		this.loader = loader;
		this.logger = logger;
	}

	public static @Nullable FileConfig load(
		@NotNull final String file,
		@Nullable final URL defaultValue,
		@NotNull final Path path,
		@NotNull final Logger logger,
		final UnaryOperator<ConfigurationOptions> options
	) {
		final var fileName = file.endsWith(".conf") ? file : file + ".conf";

		final var loader = loader(path.resolve(fileName), options);

		try {
			final var node = loader.load();
			if (defaultValue != null) {
				node.mergeFrom(loader(defaultValue, options).load());
			}
			loader.save(node);
		} catch (ConfigurateException e) {
			logger.error("Error loading config file: {}", e.getMessage());
			return null;
		}
		return new FileConfig(fileName, loader, path, logger);
	}

	public static @Nullable FileConfig load(
		@NotNull final String file,
		@Nullable final URL defaultValue,
		@NotNull final Path path,
		@NotNull final Logger logger
	) {
		return load(file, defaultValue, path, logger, opts -> opts.shouldCopyDefaults(true).header(HEADER));
	}

	@Override
	public @NotNull CompletableFuture<Boolean> reload() {
		return CompletableFuture.supplyAsync(() -> {
			try {
				final var node = loader.load();
				loader.save(node);
				return true;
			} catch (ConfigurateException exception) {
				logger.error("Could not reload configuration file", exception);
				return false;
			}
		});
	}

	@Override
	public @NotNull ConfigurationLoader<? extends ConfigurationNode> loader() {
		return this.loader;
	}

	private static @NotNull HoconConfigurationLoader loader(
		@NotNull final URL url,
		@NotNull final UnaryOperator<ConfigurationOptions> options
	) {
		return HoconConfigurationLoader.builder()
			       .defaultOptions(options)
			       .url(url)
			       .build();
	}

	private static @NotNull HoconConfigurationLoader loader(
		@NotNull final Path path,
		@NotNull final UnaryOperator<ConfigurationOptions> options

	) {
		return HoconConfigurationLoader.builder()
			       .defaultOptions(options)
			       .path(path)
			       .build();
	}

	public @NotNull String configFile() {
		return configFile;
	}

	public @NotNull String key(@NotNull final String key) {
		return value(key, String.class, key);
	}

	public <T> @NotNull T value(
		@NotNull final String key,
		@NotNull final Class<T> type,
		@NotNull final T defaultValue
	) {
		try {
			final Object[] args = key.split("\\.");
			final var node = loader.load();
			return node.node(args).get(type, defaultValue);
		} catch (ConfigurateException exception) {
			logger.error("Error loading config file: {}", exception.getMessage());
			return defaultValue;
		}

	}


	public @NotNull List<String> keyList(@NotNull final String key) {
		try {
			final var node = loader.load();

			final Object[] args = key.split("\\.");

			return node.node(args).getList(String.class, List.of("LIST_NOT_FOUND"));
		} catch (ConfigurateException exception) {
			logger.error("Error loading config file: {}", exception.getMessage());
			return List.of("LIST_NOT_FOUND");
		}
	}

	public @NotNull Material material(@NotNull final String key) {
		return value(key, Material.class, Material.STONE);
	}

	public @NotNull Path path() {
		return path;
	}

	public @NotNull Logger logger() {
		return logger;
	}

}
