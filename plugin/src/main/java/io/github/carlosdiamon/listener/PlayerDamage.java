package io.github.carlosdiamon.listener;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@Singleton
public class PlayerDamage implements Listener {

	@Inject private ListenerManager listenerManager;
	@Inject private UhcPlayerStorage storage;
	@Inject private MessageHandler messageHandler;
	private final List<UUID> playerDamage;

	public PlayerDamage() {
		this.playerDamage = new LinkedList<>();
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerDamage(final EntityDamageEvent event) {
		if (!(event.getEntity() instanceof Player player)) {
			return;
		}

		if (event.isCancelled()) {
			return;
		}

		final var reference = storage.getPlayer(player.getUniqueId());

		if (reference == null || !reference.isLife() || playerDamage.contains(player.getUniqueId())) {
			return;
		}

		final var alivePlayers = storage.lifePlayers();

		playerDamage.add(player.getUniqueId());

		if (alivePlayers.size() >= playerDamage.size() - 1) {
			messageHandler.send(
				Bukkit.getOnlinePlayers(),
				"game.iron-man",
				DecorationType.INFO,
				ComponentArgument.resolveObject(player.name())
				);
			listenerManager.unload(this);
		}
	}

}
