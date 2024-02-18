package io.github.carlosdiamon.world;

import io.github.carlosdiamon.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.util.PropertiesHandler;
import io.github.carlosdiamon.espectraluhc.world.WorldGenerator;
import io.github.carlosdiamon.espectraluhc.world.WorldManager;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.InjectAll;
import team.unnamed.inject.InjectIgnore;
import team.unnamed.inject.Named;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@InjectAll
public class WorldManagerImpl implements WorldManager {

	@Named("datapack") private Path path;
	private PropertiesHandler properties;
	private WorldGenerator worldGenerator;
	private PluginExecutor pluginExecutor;
	private MessageHandler messageHandler;
	private ConfigHandler<UhcConfig> configHandler;
	private UhcWorld uhcWorld;
	private Logger logger;
	private Uhc uhc;


	@InjectIgnore private boolean isWorldLoaded;
	@Override
	public void createWorld(
		@NotNull final Player sender,
		final long seed
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(sender, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		isWorldLoaded = true;

		final var worldName = configHandler.get().world().levelNameFormat().formatted(UUID.randomUUID().getMostSignificantBits());
		Bukkit.getServer().setWhitelist(true);
		properties.setProperty("level-seed", String.valueOf(seed));

		pluginExecutor.run(() -> {

			try {
				addDatapack(worldName);
			} catch (IOException e) {
				logger.error("[WorldManager] Error adding the datapack", e);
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

			isWorldLoaded = false;
			pluginExecutor.runLater(() -> Bukkit.getServer().reload(), 20L * 60); // xd
		});

	}

	// ._.xd
	private void addDatapack(@NotNull final String folderName) throws IOException {

		final var datapacks = configHandler.get().world().datapacks();

		if (datapacks == null || datapacks.isEmpty()) {
			logger.info("[DatapackLoader] The config datapacks is empty");
			return;
		}


		final var name = uhcWorld.name();

		if (!Files.exists(path)) {
			try {
				Files.createDirectories(path);
				logger.info("[DatapackLoader] Created the directory {}", path);
			} catch (IOException e) {
				logger.error("[DatapackLoader] Error creating the directory {}", path, e);
			}
		}



		if (name == null) {
			logger.error("[DatapackLoader] The uhcworld name is null");
			return;
		}


		final var worldFolder = Bukkit.getWorldContainer().toPath().resolve(name);

		Files.createDirectories(worldFolder);
		Files.createDirectories(worldFolder.resolve("datapacks"));

		for (final var datapack : datapacks) {
			final var source = path.resolve(datapack);
			final var target = worldFolder.resolve("datapacks").resolve(datapack);

			if (Files.exists(source)) {
				Files.copy(source, target);
				logger.info("[DatapackLoader] Copied the datapack {} to {}", source, target);
			} else {
				logger.error("[DatapackLoader] The datapack {} does not exist", source);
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
