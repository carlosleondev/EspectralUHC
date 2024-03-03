package io.github.carlosdiamon.espectraluhc.loot.listener;

import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.LootManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.RandomUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import team.unnamed.inject.Inject;

import java.util.ArrayList;

public class LootListener implements Listener {

	@Inject private LootManager manager;

	@EventHandler(priority = EventPriority.LOWEST)
	public void onLoot(final LootGenerateEvent event) {
		final var structure = manager.structure(event.getLootTable().getKey());
		if (structure == null || !structure.isActive()) {
			return;
		}

		final var loot = new ArrayList<ItemStack>(event.getLoot().size());

		for (final var item : event.getLoot()) {
			final var lootItem = structure.getLoot(item.getType().getKey());

			if (lootItem == null) {
				loot.add(item);
				continue;
			}

			if (!lootItem.add()) {
				continue;
			}

			if (lootItem.min() == lootItem.max()) {
				item.setAmount(lootItem.min());
			} else {
				item.setAmount(RandomUtil.randomInt(lootItem.min(), lootItem.max()));
			}

			loot.add(item);
		}

		event.setLoot(loot);
	}

}
