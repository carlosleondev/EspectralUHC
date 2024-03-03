package io.github.carlosdiamon.espectraluhc.player;

import io.github.carlosdiamon.espectraluhc.espectraluhc.player.event.UhcPlayerDeathEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.event.UhcPlayerInteractEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import team.unnamed.inject.Inject;

public class UhcEventDispatcher
	implements Listener {

	@Inject private UhcPlayerStorage storage;
	@Inject private Uhc uhc;

	@EventHandler(priority = EventPriority.LOWEST)
	public void onInteract(final PlayerInteractAtEntityEvent event) {
		final var player = event.getPlayer();
		final var uhcPlayer = storage.getPlayer(player.getUniqueId());

		final var entity = event.getRightClicked();

		if (uhcPlayer == null || !(entity instanceof Player target)) {
			return;
		}

		final var uhcEntity = storage.getPlayer(target.getUniqueId());

		Bukkit.getPluginManager()
			.callEvent(new UhcPlayerInteractEvent(
				uhcPlayer,
				player,
				uhcEntity,
				target
			));
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onDamage(final EntityDamageEvent event) {
		if (!(event.getEntity() instanceof Player)) {
			return;
		}

		if (uhc.stage() == Stage.LOBBY
		    && (event.getCause() != EntityDamageEvent.DamageCause.SUICIDE &&
		        event.getCause() != EntityDamageEvent.DamageCause.VOID)
		) {
			event.setCancelled(true);
		}
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onDeath(final PlayerDeathEvent event) {
		final var player = event.getEntity();
		final var uhcPlayer = storage.getPlayer(player.getUniqueId());
		if (uhcPlayer == null) {
			return;
		}

		final var damager = player.getKiller();
		final var uhcDamager = damager == null ?
		                       null :
		                       storage.getPlayer(damager.getUniqueId());
		Bukkit.getPluginManager()
			.callEvent(new UhcPlayerDeathEvent(
				uhcPlayer,
				player,
				damager,
				uhcDamager
			));
	}
}