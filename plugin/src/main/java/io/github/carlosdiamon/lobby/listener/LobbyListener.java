package io.github.carlosdiamon.lobby.listener;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.lobby.config.LobbyConfig;
import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.lobby.LobbyService;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class LobbyListener implements Listener {

	@Inject private Lobby lobby;
	@Inject private ConfigHandler<LobbyConfig> configHandler;
	@Inject private LobbyService lobbyService;

	@EventHandler
	public void pvpPlayer(final EntityDamageEvent event) {
		if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
			return;
		}

		if (event.getEntity() instanceof Player) {
			event.setCancelled(true);
		}
	}
	@EventHandler
	public void onRide(final PlayerInteractAtEntityEvent event) {
		final var player = event.getPlayer();
		if (!player.hasPermission("uhc.lobby.ride")) {
			return;
		}

		final var entity = event.getRightClicked();
		if (!(entity instanceof Player target) || target.getGameMode() == GameMode.CREATIVE) {
			return;
		}

		player.addPassenger(target);
	}

	@EventHandler
	public void playerFood(final FoodLevelChangeEvent event) {
		event.setCancelled(true);
	}

	@EventHandler
	public void playerPlaceBlock(final BlockPlaceEvent event) {
		event.setCancelled(!event.getPlayer().hasPermission("uhc.lobby.bypass"));
	}

	@EventHandler
	public void playerBreakBlock(final BlockPlaceEvent event) {
		event.setCancelled(!event.getPlayer().hasPermission("uhc.lobby.bypass"));
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void playerJoin(final PlayerJoinEvent event) {
		final var loc = lobby.spawnLocation();
		final var player = event.getPlayer();
		if (loc != null) {
			TeleportUtil.teleportPlayer(player, loc);
		}
		player.setGameMode(configHandler.get().lobbyGameMode());
	}

	@EventHandler
	public void respawn(final PlayerRespawnEvent event) {
		final var loc = lobby.spawnLocation();
		if (loc != null) {
			TeleportUtil.teleportPlayer(event.getPlayer(), loc);
		} else {
			event.setRespawnLocation(event.getPlayer().getWorld().getSpawnLocation());
		}
	}


}
