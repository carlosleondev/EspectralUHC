package io.github.carlosdiamon.espectraluhc.world;

import io.github.carlosdiamon.espectraluhc.espectraluhc.world.WorldGenerator;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.codehaus.plexus.util.FileUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.io.IOException;

public class DefaultWorldGenerator
	implements WorldGenerator {

	private final Logger logger;

	@Inject
	public DefaultWorldGenerator(final Logger logger) {
		this.logger = logger;
	}

	@Override
	public @Nullable World create(
		final @NotNull String name,
		final World.@NotNull Environment environment,
		final @NotNull WorldType type,
		final long seed
	) {
		final var worldCreator = new WorldCreator(name);
		worldCreator.environment(environment);
		worldCreator.type(type);
		if (seed != -1) {
			worldCreator.seed(seed);
			logger.info("Creating world {} with seed {}", name, seed);
		}
		return worldCreator.createWorld();
	}

	@Override
	public @Nullable World create(final @NotNull String name) {
		return create(name, World.Environment.NORMAL, WorldType.NORMAL, -1);
	}

	@Override
	public @Nullable World create(final @NotNull String name, final long seed) {
		return create(name, World.Environment.NORMAL, WorldType.NORMAL, seed);
	}

	@Override
	public void delete(
		@Nullable final World world,
		final boolean save
	) {
		if (world == null) {
			logger.error("World is null, can't delete it");
			return;
		}
		Bukkit.unloadWorld(world, save);

		try {
			FileUtils.deleteDirectory(world.getWorldFolder());
		} catch (IOException e) {
			logger.error("Error while deleting Directory world {}", world.getName(), e);
		}

	}

}
