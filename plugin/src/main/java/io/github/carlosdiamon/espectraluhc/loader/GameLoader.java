package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.backup.BackupGame;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.lobby.FaweLobby;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import io.github.carlosdiamon.espectraluhc.world.WorldService;
import io.github.carlosdiamon.espectraluhc.world.config.WorldConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.RenderType;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

public class GameLoader implements Loader {

	@Inject private PluginExecutor pluginExecutor;
	@Inject private BackupGame backupGame;
	@Inject private UhcWorld uhcWorld;
	@Inject private WorldService worldService;
	@Inject private ConfigHandler<WorldConfig> configHandler;
	@Inject private GameConfigurationData data;
	@Inject private Uhc uhc;
	@Inject private FaweLobby lobby;
	@Inject private Logger logger;
	@Override
	public void load() {
		if (backupGame.exists()) {
			backupGame.load();
			return;
		}

		try {
			Bukkit.getScoreboardManager()
				.getMainScoreboard()
				.registerNewObjective("vida", Criteria.HEALTH, Component.text("\\u2665", NamedTextColor.RED), RenderType.HEARTS)
				.setDisplaySlot(DisplaySlot.PLAYER_LIST);
		} catch (final IllegalArgumentException ex) {
			logger.warn("[GameLoader] Objective HEALTH is now active.");
		}

		pluginExecutor.run(() -> {
			final var config = configHandler.get();

			uhcWorld.worlds().forEach(world -> {
				world.setDifficulty(config.difficulty());
				world.setSpawnLocation(0, world.getSpawnLocation().getBlockY(), 0);
				world.getWorldBorder().setCenter(0, 0);
				world.setGameRule(GameRule.DO_FIRE_TICK, false);
				world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
				world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
				world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
				world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
				world.getWorldBorder().setSize(data.borderSize());
			});

			lobby.generate(uhcWorld.world());

			pluginExecutor.runLater(() -> worldService.worldChunky(), 20L * 10L);
		});
	}

	@Override
	public void unload() {
		worldService.cancelChunky();
		if (uhc.stage() != Stage.UHC) {
			return;
		}

		backupGame.save();
	}
}
