package io.github.carlosdiamon.espectraluhc.player.listener;

import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.lobby.config.LobbyConfig;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerImpl;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

public class PlayerJoinListener
	implements Listener {

	@Inject private ConfigHandler<LobbyConfig> configHandler;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private MessageHandler messageHandler;
	@Inject private Logger logger;
	@Inject private Uhc uhc;


	@EventHandler(priority = EventPriority.LOWEST)
	public void onPlayerJoin(final PlayerJoinEvent event) {
		final var player = event.getPlayer();
		var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (player.getGameMode() != GameMode.SURVIVAL) { // scatter
			player.setWalkSpeed(0.2F);
			player.setInvulnerable(false);
		}

		if (uhcPlayer != null) {

			if (!uhcPlayer.isLife()) {
				player.setGameMode(GameMode.SPECTATOR);
			}

			return;
		}

		uhcPlayer = new UhcPlayerImpl(player);
		if (uhc.stage() != Stage.LOBBY) {
			logger.info(
				"[PlayerListener] Player {} joined in the game, but the game has already started. " +
				"[life=false]",
				player.getName());
			uhcPlayer.life(false);
			player.setGameMode(GameMode.SPECTATOR);
		} else {
			player.setGameMode(configHandler.get().lobbyGameMode());
		}

		playerStorage.savePlayer(uhcPlayer);
	}

	@EventHandler
	public void onLogin(PlayerLoginEvent event) {
		if (uhc.stage() == Stage.LOBBY) {
			return;
		}

		final var player = event.getPlayer();

		if (player.isWhitelisted()
		    || PermissionHelper.hasPermission(player, "player.spectator", "host")
		) {
			return;
		}

		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcPlayer != null && uhcPlayer.isLife()) {
			return;
		}

		event.disallow(
			PlayerLoginEvent.Result.KICK_WHITELIST,
			messageHandler.replacing(player, "player.error.no-spectate")
		);
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onQuit(final PlayerQuitEvent event) {
		final var player = event.getPlayer();
		final var uhcplayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhc.stage() != Stage.LOBBY || uhcplayer == null || uhcplayer.hasTeam()) {
			return;
		}

		playerStorage.removePlayer(player.getUniqueId());
		logger.info("[PlayerListener] Player {} left the game.", player.getName());
	}
}
