package io.github.carlosdiamon.listener.game;

import io.github.carlosdiamon.uhc.setting.GameSetting;
import io.papermc.paper.event.player.PlayerBedFailEnterEvent;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class BedNerf implements Listener {

	@Inject GameSetting setting;
	@EventHandler
	public void nerfExplosion(final PlayerBedFailEnterEvent event) {
		if (!setting.bedNerfEnabled().value()) {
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
