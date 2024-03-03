package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.backup.BackupGame;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loader.Loader;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.world.WorldGenerator;
import io.github.carlosdiamon.espectraluhc.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PropertiesHandler;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameRule;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.RenderType;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

public class GameLoader implements Loader {

	@Inject private PluginExecutor pluginExecutor;
	@Inject private BackupGame backupGame;
	@Inject private UhcWorld uhcWorld;
	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private PropertiesHandler propertiesHandler;
	@Inject private MessageHandler messageHandler;
	@Inject private WorldGenerator wg;
	@Inject private Uhc uhc;
	@Inject private Lobby lobby;
	@Inject private Logger logger;
	@Override
	public void load() {
		pluginExecutor.timerAsync(() -> {
			final var players = Bukkit.getOnlinePlayers();
			switch (uhc.stage()) {
				case LOBBY -> players.forEach(player -> player.sendActionBar(messageHandler.replacing(player, "lobby.stage")));
				case UHC -> players.forEach(player -> {
					final var pvp = uhc.pvpChapter();
					final var resolver = Placeholder.component("argument_pvp", uhc.currentChapter() >= pvp ? Component.text("ON", NamedTextColor.GREEN) : Component.text("OFF", NamedTextColor.RED));
					player.sendActionBar(messageHandler.replacing(player, "chapter.stage", resolver));
				});
			}
		}, 0, 20L);

		if (backupGame.exists()) {
			backupGame.load();
			return;
		}
		// pedido por Fedewii, el plugin TAB lo hace del re mal csm.
		try {
			Bukkit.getScoreboardManager()
				.getMainScoreboard()
				.registerNewObjective("vida", "health", Component.text("\\u2665", NamedTextColor.RED), RenderType.HEARTS)
				.setDisplaySlot(DisplaySlot.PLAYER_LIST);
		} catch (final IllegalArgumentException ex) {
			logger.warn("objective HEALTH is now active.");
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
				world.setSpawnLocation(0, world.getSpawnLocation().getBlockY(), 0);
				world.getWorldBorder().setCenter(0, 0);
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
