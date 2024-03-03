package io.github.carlosdiamon.espectraluhc.listener;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import team.unnamed.inject.Inject;

public class CustomItemListener
	implements Listener {

	@Inject private PluginExecutor pluginExecutor;


	@EventHandler
	public void craftItem(PrepareItemCraftEvent event) {
		final var recipe = event.getRecipe();
		if (recipe == null) {
			return;
		}

		final var item = recipe.getResult();

		if (item.getType() != Material.GOLDEN_APPLE || !item.hasItemMeta()) {
			return;
		}

		if (!item.getItemMeta().hasCustomModelData() || item.getItemMeta().getCustomModelData() != 312) {
			return;
		}

		final var matrix = event.getInventory().getMatrix();
		final var itemCenter = matrix[4];

		if (itemCenter.getType() != Material.PLAYER_HEAD || !itemCenter.hasItemMeta()) {
			return;
		}

		final var offlinePlayer = ((SkullMeta) itemCenter.getItemMeta()).getOwningPlayer();

		if (offlinePlayer == null) {
			return;
		}

		final var playerName = offlinePlayer.getName() + "'s Head";

		item.editMeta(meta -> meta.displayName(Component.text("Golden " + playerName, NamedTextColor.GOLD)));
		event.getInventory().setResult(item);
	}

	@EventHandler
	public void anvilItem(PrepareAnvilEvent event) {
		final var inventory = event.getInventory();
		final var item = inventory.getFirstItem();

		if (item == null || item.getType() != Material.GOLDEN_APPLE || !item.hasItemMeta()) {
			return;
		}

		if (!item.getItemMeta().hasCustomModelData() || item.getItemMeta().getCustomModelData() != 312) {
			return;
		}
		event.setResult(item);
	}

	@EventHandler
	public void eatItem(PlayerItemConsumeEvent event) {
		final var item = event.getItem();
		final var player = event.getPlayer();

		if (item.getType() != Material.GOLDEN_APPLE || !item.hasItemMeta()) {
			return;
		}

		if (!item.getItemMeta().hasCustomModelData() || item.getItemMeta().getCustomModelData() != 312) {
			return;
		}

		pluginExecutor.runLater(() -> {
			player.removePotionEffect(PotionEffectType.ABSORPTION);
			player.removePotionEffect(PotionEffectType.REGENERATION);
		}, 1L);

		pluginExecutor.runLater(() -> {
			player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 5, 2));
			player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 20 * 120, 1));
		}, 3L);
	}

}
