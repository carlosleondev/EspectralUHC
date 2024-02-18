package io.github.carlosdiamon.loader;

import io.github.carlosdiamon.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.backup.BackupGame;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.loader.Loader;
import io.github.carlosdiamon.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.util.PropertiesHandler;
import io.github.carlosdiamon.espectraluhc.world.WorldGenerator;
import io.github.carlosdiamon.world.UhcWorld;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameRule;
import team.unnamed.inject.Inject;

public class GameLoader implements Loader {

	@Inject private PluginExecutor pluginExecutor;
	@Inject private BackupGame backupGame;
	@Inject private UhcWorld uhcWorld;
	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private PropertiesHandler propertiesHandler;
	@Inject private WorldGenerator wg;
	@Inject private Uhc uhc;
	@Inject private Lobby lobby;
	@Override
	public void load() {
		if (backupGame.exists()) {
			backupGame.load();
			return;
		}

		pluginExecutor.run(() -> {
			final var name = propertiesHandler.getProperty("level-old-name");

			if (name != null && name.isEmpty()) {

				final var world = Bukkit.getWorld(name);

				if (world != null) {
					wg.delete(Bukkit.getWorld(name), false);
				}
			}

			final var config = configHandler.get().world();

			final var worldBorder = config.defaultBorderSize();

			uhcWorld.worldsNotIgnored().forEach(world -> {
				world.setDifficulty(Difficulty.PEACEFUL);
				world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
				world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
				world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
				world.getWorldBorder().setSize(worldBorder);
			});

			lobby.build(uhcWorld.world());
		});
	}

	@Override
	public void unload() {
		if (uhc.stage() != Stage.UHC) {
			return;
		}
		backupGame.save();

	}
}
