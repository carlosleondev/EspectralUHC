package io.github.carlosdiamon.player.listener;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.player.UhcPlayerImpl;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;


public class PlayerListener implements Listener {

	@Inject private UhcPlayerStorage playerStorage;
	@Inject private Uhc uhc;
	@Inject private Logger logger;

	@EventHandler(priority = EventPriority.LOWEST)
	public void onPlayerJoin(final PlayerJoinEvent event) {
		final var player = event.getPlayer();
		var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcPlayer != null) {
			return;
		}

		uhcPlayer = new UhcPlayerImpl(player);
		if (uhc.stage() != Stage.LOBBY) {
			logger.info("[PlayerListener] Player {} joined in the game, but the game has already started. [life=false]", player.getName());
			uhcPlayer.life(false);
		}

		playerStorage.savePlayer(uhcPlayer);
	}
}
