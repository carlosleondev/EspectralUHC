package io.github.carlosdiamon.espectraluhc.lobby.listener;

import io.github.carlosdiamon.espectraluhc.player.event.UhcPlayerInteractEvent;
import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class LobbyListener implements Listener {

	@Inject private Lobby lobby;
	@EventHandler
	public void respawn(final PlayerRespawnEvent event) {
		final var location = lobby.spawnLocation();
		if (location != null) {
			TeleportUtil.teleportPlayer(event.getPlayer(), location);
		} else {
			event.setRespawnLocation(event.getPlayer().getWorld().getSpawnLocation());
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onJoin(final PlayerJoinEvent event) {

		final var player = event.getPlayer();
		final var location = lobby.spawnLocation();
		if (location != null) {
			TeleportUtil.teleportPlayer(player, location);
		}
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onDamage(final EntityDamageEvent event) {
		if (!(event.getEntity() instanceof Player) || event.isCancelled()) {
			return;
		}

		if (event.getCause() != EntityDamageEvent.DamageCause.SUICIDE &&
		    event.getCause() != EntityDamageEvent.DamageCause.VOID
		) {
			event.setCancelled(true);
		}
	}

	@EventHandler
	public void onAdvancement(final PlayerAdvancementDoneEvent event) {
		final var player = event.getPlayer();
		final var advancement = event.getAdvancement();
		for (final var criteria : advancement.getCriteria()) {
			player.getAdvancementProgress(advancement).revokeCriteria(criteria);
		}
	}

	@EventHandler
	public void onBlockBreak(final BlockBreakEvent event) {
		event.setCancelled(!PermissionHelper.hasPermission(event.getPlayer(), "host.lobby"));
	}

	@EventHandler
	public void onBlockPlace(final BlockPlaceEvent event) {
		event.setCancelled(!PermissionHelper.hasPermission(event.getPlayer(), "host.lobby"));
	}

	@EventHandler
	public void interactByPlayer(final UhcPlayerInteractEvent event) {
		final var player = event.player();

		if (!PermissionHelper.hasPermission(player, "player.ride")) {
			return;
		}

		final var target = event.uhcInteract();
		if (target == null) {
			return;
		}

		if (target.isRide()) {
			player.addPassenger(event.playerInteract());
		}
	}

	@EventHandler
	public void playerFoodLevelChange(final FoodLevelChangeEvent event) {
		event.setCancelled(true);
	}

}
