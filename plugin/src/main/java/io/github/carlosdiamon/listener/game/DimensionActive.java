package io.github.carlosdiamon.listener.game;

import com.github.benmanes.caffeine.cache.AsyncCache;
import io.github.carlosdiamon.cooldown.CooldownMap;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.uhc.setting.GameSetting;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Singleton
public class DimensionActive
	implements Listener {

	@Inject private GameSetting settings;
	@Inject private MessageHandler messageHandler;
	private final CooldownMap<UUID> cooldown = CooldownMap.create(
		Duration.of(
			30,
			ChronoUnit.SECONDS
		)
	);

	@EventHandler
	public void onDimension(final PlayerPortalEvent event) {
		final var player = event.getPlayer();
		final var cause = event.getCause();

		if (cause == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL && !settings.netherEnabled()
			                                                                 .value()) {
			event.setCancelled(true);
			if (cooldown.expired(player.getUniqueId())) {
				cooldown.add(player.getUniqueId());
				messageHandler.send(player, "uhc.settings.nether-disabled", DecorationType.INFO);
			}
			return;
		}

		if (cause == PlayerTeleportEvent.TeleportCause.END_PORTAL && !settings.endEnabled()
			                                                              .value()) {
			event.setCancelled(true);
			if (cooldown.expired(player.getUniqueId())) {
				cooldown.add(player.getUniqueId());
				messageHandler.send(player, "player.end-disabled", DecorationType.INFO);
			}
		}
	}
}
