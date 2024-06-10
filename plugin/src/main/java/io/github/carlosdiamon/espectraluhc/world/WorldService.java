package io.github.carlosdiamon.espectraluhc.world;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.espectraluhc.world.config.WorldConfig;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class WorldService {
	@Inject private ConfigHandler<WorldConfig> configHandler;
	@Inject private UhcWorld uhcWorld;
	@Inject private Lobby lobby;
	@Inject private MessageHandler messageHandler;
	@Inject private Logger logger;
	@Inject private Plugin plugin;

	public void build(@NotNull final Player player) {
		final var world = uhcWorld.world();
		if (world == null) {
			messageHandler.send(
				player,
				"world.error.not.found",
				DecorationType.ERROR,
				ComponentArgument.resolveObject(uhcWorld.name()));
			return;
		}

		lobby.build(world)
			.thenAccept(location -> Bukkit.getOnlinePlayers()
				                        .forEach(ref -> TeleportUtil.teleportPlayer(ref, location)));
	}

	public void destroy(@NotNull final Player player) {
		final var world = uhcWorld.world();
		if (world == null) {
			messageHandler.send(
				player,
				"world.error.not.found",
				DecorationType.ERROR,
				ComponentArgument.resolveObject(uhcWorld.name()));
			return;
		}

		lobby.destroy(world);
	}

	public void prepareWorld(int borderSize) {
		uhcWorld.worlds().forEach(world -> {
			world.setDifficulty(configHandler.get().difficulty());
			world.getWorldBorder().setSize(borderSize * 2);
			world.setGameRule(GameRule.NATURAL_REGENERATION, false);
			world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
			world.setGameRule(GameRule.DO_WEATHER_CYCLE, true);
			world.setGameRule(GameRule.DO_MOB_SPAWNING, true);
			world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, true);
			world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, false);
			world.getWorldBorder().setWarningDistance(0);
			world.setTime(0);
			world.setPVP(true);
		});
	}

	public void worldChunky() { // No pido que me perdonen, es algo que me pidieron.
		final var config = configHandler.get().chunkyLoader();
		if (!config.enabled()) {
			return;
		}

		if (!plugin.getServer().getPluginManager().isPluginEnabled("Chunky")) {
			logger.error("[WorldService] Chunky is not enabled or not found.");
			return;
		}

		final var sender = Bukkit.getConsoleSender();
		uhcWorld.worlds().forEach(w -> {
			final var size = config.validateWorld(w);
			if (size != -1) {
				Bukkit.dispatchCommand(sender, "chunky world " + w.getName());
				Bukkit.dispatchCommand(sender, "chunky radius " + size * 2);
				Bukkit.dispatchCommand(sender, "chunky start");
				Bukkit.dispatchCommand(sender, "chunky confirm");
			}
		});
	}

	public void cancelChunky() {
		final var chunkyWork = Bukkit.getScheduler().getActiveWorkers().stream()
			                       .filter(w -> w.getOwner().getName().equalsIgnoreCase("chunky"))
			                       .toList();

		if (chunkyWork.isEmpty()) {
			return;
		}

		final var sender = Bukkit.getConsoleSender();
		Bukkit.dispatchCommand(sender, "chunky cancel");
		Bukkit.dispatchCommand(sender, "chunky confirm");
	}
}
