package io.github.carlosdiamon.espectraluhc.listener.game;

import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.papermc.paper.event.player.PlayerBedFailEnterEvent;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class BedNerf implements Listener {

	@Inject private GameConfigurationData data;
	@EventHandler
	public void nerfExplosion(final PlayerBedFailEnterEvent event) {
		if (!data.bedNerfEnabled()) {
			return;
		}

		if (event.getFailReason() == PlayerBedFailEnterEvent.FailReason.NOT_POSSIBLE_HERE) {
			event.setWillExplode(false);
			final var loc = event.getBed().getLocation();
			loc.getBlock().setType(Material.AIR);
			loc.createExplosion(2.0f, true, true);
		}
	}

}
