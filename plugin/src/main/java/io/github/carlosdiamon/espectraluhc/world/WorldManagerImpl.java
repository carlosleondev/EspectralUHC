package io.github.carlosdiamon.espectraluhc.world;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PropertiesHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.world.WorldGenerator;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.world.WorldManager;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;


public class WorldManagerImpl implements WorldManager {

	@Inject @Named("data-pack") private Path path;
	@Inject private PropertiesHandler properties;
	@Inject private WorldGenerator worldGenerator;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private MessageHandler messageHandler;
	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private UhcWorld uhcWorld;
	@Inject private Logger logger;
	@Inject private Uhc uhc;

	@Override
	public void createWorld(
		@NotNull final Player sender,
		final long seed
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(sender, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		final var worldName = configHandler.get().world().levelNameFormat().formatted(UUID.randomUUID().getMostSignificantBits());
		Bukkit.getServer().setWhitelist(true);
		properties.setProperty("level-seed", String.valueOf(seed));

		pluginExecutor.run(() -> {

			try {
				addDatapack(worldName);
			} catch (IOException e) {
				logger.error("[WorldManager] Error adding the data-pack", e);
			}

			final var world = worldGenerator.create(worldName, seed);

			if (world == null) {
				messageHandler.send(sender, "world.error.creation", DecorationType.ERROR);
				return;
			}

			Bukkit.getOnlinePlayers().forEach(player -> player.teleportAsync(world.getSpawnLocation()));

			worldGenerator.create(worldName + "_nether", World.Environment.NETHER, WorldType.NORMAL, seed);
			logger.info("[WorldManager] Nether world created");
			worldGenerator.create(worldName + "_the_end", World.Environment.THE_END, WorldType.NORMAL, seed);
			properties.setProperty("level-name", worldName);
			logger.info("[WorldManager] The end world created");

			final var oldName = properties.getProperty("level-name");

			properties.setProperty("level-old-name", oldName);
			properties.setProperty("level-name", worldName);
			properties.save();

			worldGenerator.delete(Bukkit.getWorld(oldName + "_nether"), false);
			worldGenerator.delete(Bukkit.getWorld(oldName + "_the_end"), false);

			pluginExecutor.runLater(() -> Bukkit.getServer().reload(), 20L * 60); // xd
		});

	}

	@Override
	public void seedWorld(
		@NotNull final Player sender,
		final long seed
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(sender, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		properties.setProperty("level-seed", seed);
		messageHandler.send(sender, "world.seed", DecorationType.SUCCESS, ComponentArgument.resolveObject(seed));
		properties.save();
	}

	// ._.xd
	private void addDatapack(@NotNull final String worldName) throws IOException {
		// TODO: 27-02-2024 | Improve this implementation when it is required to create world.
		final var datapacks = configHandler.get().world().datapacks();

		if (datapacks == null || datapacks.isEmpty()) {
			logger.info("[DatapackLoader] The config data-packs is empty");
			return;
		}

		if (!Files.exists(path)) {
			logger.error("[DatapackLoader] The data-pack folder does not exist");
		}

		final var worldFolder = Bukkit.getWorldContainer().toPath().resolve(worldName);

		Files.createDirectories(worldFolder);
		Files.createDirectories(worldFolder.resolve("data-packs"));

		for (final var datapack : datapacks) {
			final var source = path.resolve(datapack);
			final var target = worldFolder.resolve("data-packs").resolve(datapack);

			if (Files.exists(source)) {
				Files.copy(source, target);
				logger.info("[Data-packLoader] Copied the data-pack {} to {}", source, target);
			} else {
				logger.error("[Data-packLoader] The data-pack {} does not exist", source);
			}
		}

	}


	@Override
	public void unloadWorld(
		final @NotNull Player sender,
		final @NotNull World world
	) {
		final var resolver = ComponentArgument.resolveObject(world.getName());
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(sender, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		if (uhcWorld.name().equals(world.getName())) {
			messageHandler.send(sender, "world.error.unloaded", DecorationType.ERROR, resolver);
			return;
		}

		pluginExecutor.run(() -> worldGenerator.delete(world, false));
		messageHandler.send(sender, "world.delete", DecorationType.SUCCESS, resolver);
		logger.info("[WorldManager] World {} deleted", uhcWorld.name());
	}

	@Override
	public @NotNull List<World> allWorlds() {
		return Bukkit.getWorlds();
	}


}
