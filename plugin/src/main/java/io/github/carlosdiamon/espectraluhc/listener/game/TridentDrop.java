package io.github.carlosdiamon.espectraluhc.listener.game;

import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import org.bukkit.Material;
import org.bukkit.entity.Drowned;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class TridentDrop
	implements Listener {

	@Inject private GameConfigurationData data;

	@EventHandler
	public void drownedDrop(final EntityDeathEvent event) {
		if (!data.tridentDrop()) {
			return;
		}

		if (!(event.getEntity() instanceof Drowned drowned)) {
			return;
		}
		final var trident = drowned.getActiveItem();
		if (trident.getType() == Material.TRIDENT) {
				drowned.clearActiveItem();
				drowned.getWorld()
					.dropItemNaturally(drowned.getLocation(), trident);
		}
	}
}
