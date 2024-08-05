package io.github.carlosdiamon.espectraluhc.item.listener;

import io.github.carlosdiamon.espectraluhc.item.CustomItem;
import io.github.carlosdiamon.espectraluhc.item.ItemManager;
import io.github.carlosdiamon.espectraluhc.item.action.ClickableType;
import io.github.carlosdiamon.espectraluhc.item.type.CraftItem;
import io.github.carlosdiamon.espectraluhc.item.type.InteractionItem;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import team.unnamed.inject.Inject;

public class CustomItemListener implements Listener {

	@Inject private ItemManager manager;

	@EventHandler(priority = EventPriority.LOW)
	public void onCraft(final CraftItemEvent event) {
		final var result = event.getRecipe().getResult();
		final var identifier = getIdentifier(result);

		if (identifier == null) {
			return;
		}

		if (manager.getItem(identifier) instanceof CraftItem craft) {
			event.setCancelled(!craft.data().isEnable());
		}
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onInteract(final PlayerInteractEvent event) {
		final var identifier = getIdentifier(event.getItem());

		if (identifier == null) {
			return;
		}

		final var customItem= manager.getItem(identifier);

		if (customItem == null) {
			return;
		}

		if (customItem instanceof InteractionItem interactionItem && interactionItem.action() != null) {
			interactionItem.action().onClick(event.getPlayer(), ClickableType.fromAction(event.getAction()));
		}
	}

	private String getIdentifier(final ItemStack item) {
		if (item == null) {
			return null;
		}

		final var meta = item.getItemMeta();
		if (meta == null || meta.getPersistentDataContainer().isEmpty()) {
			return null;
		}

		return meta.getPersistentDataContainer().get(CustomItem.KEY, PersistentDataType.STRING);
	}
}
