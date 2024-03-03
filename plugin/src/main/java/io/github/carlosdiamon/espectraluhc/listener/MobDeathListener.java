package io.github.carlosdiamon.espectraluhc.listener;

import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import team.unnamed.inject.Inject;

public class MobDeathListener implements Listener {

	@Inject private ConfigHandler<UhcConfig> configHandler;

	@EventHandler
	public void onMobDeath(EntityDeathEvent event) {
		if (!configHandler.get().uhc().ghastDropGold()) {
			return;
		}

		final var mob = event.getEntity();
		if (mob.getType() != EntityType.GHAST) {
			return;
		}
		final var loot = event.getDrops();
		if (!loot.isEmpty()) {
			event.getDrops().clear();
			event.getDrops().add(new ItemStack(Material.GOLD_INGOT));
		}
	}

}
