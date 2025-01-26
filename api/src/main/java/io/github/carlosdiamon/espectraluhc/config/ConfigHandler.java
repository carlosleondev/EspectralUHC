package io.github.carlosdiamon.espectraluhc.config;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;
import org.spongepowered.configurate.loader.ConfigurationLoader;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.UnaryOperator;

public class ConfigHandler<C> implements Config {

	private final AtomicReference<C> config;
	private final HoconConfigurationLoader loader;
	private final Class<C> clazz;
	private final Logger logger;

	private ConfigHandler(
		final C config,
		final Class<C> clazz,
		final HoconConfigurationLoader loader,
		final Logger logger
	) {
		this.config = new AtomicReference<>(config);
		this.loader = loader;
		this.clazz = clazz;
		this.logger = logger;
	}

	@Override
	public @NotNull CompletableFuture<Boolean> reload() {
		return CompletableFuture.supplyAsync(() -> {
			try {
				final var node = loader.load();
				final var newConfig = node.get(clazz);
				node.set(clazz, newConfig);
				loader.save(node);
				config.set(newConfig);
				return true;
			} catch (final ConfigurateException exception) {
				logger.error("Could not reload {} configuration file", clazz.getSimpleName(), exception);
				return false;
			}
		});
	}

	public @NotNull CompletableFuture<Boolean> update() {
		return CompletableFuture.supplyAsync(() -> {
			try {
				final var node = loader.load();
				node.set(clazz, config.get());
				loader.save(node);
				return true;
			} catch (final ConfigurateException exception) {
				logger.error("Could not update {} configuration file", clazz.getSimpleName(), exception);
				return false;
			}
		});
	}

	@Override
	public @NotNull ConfigurationLoader<? extends ConfigurationNode> loader() {
		return this.loader;
	}

	public @NotNull C get() {
		return this.config.get();
	}

	public static <C> ConfigHandler<C> load(
		final Logger logger,
		final Path path,
		final Class<C> clazz,
		final String file,
		final UnaryOperator<ConfigurationOptions> options
	) {
		final var name = file.endsWith(".conf") ? file : file + ".conf";

		final HoconConfigurationLoader loader = HoconConfigurationLoader.builder()
			                                        .defaultOptions(options)
			                                        .path(path.resolve(name))
			                                        .build();

		try {
			final var node = loader.load();
			final var config = node.get(clazz);
			node.set(clazz, config);
			loader.save(node);
			return new ConfigHandler<>(config, clazz, loader, logger);
		} catch (ConfigurateException exception) {
			logger.error("Could not load {} configuration file", clazz.getSimpleName(), exception);
			return null;
		}
	}

	public static <C> ConfigHandler<C> load(
		final Logger logger,
		final Path path,
		final Class<C> clazz,
		final String file
	) {
		return load(logger, path, clazz, file, opts -> opts.shouldCopyDefaults(true).header(HEADER));
	}

}