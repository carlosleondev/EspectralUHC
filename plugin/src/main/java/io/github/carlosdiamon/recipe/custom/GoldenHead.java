package io.github.carlosdiamon.recipe.custom;

import io.github.carlosdiamon.espectraluhc.recipe.CustomRecipe;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.checkerframework.checker.nullness.qual.NonNull;

public class GoldenHead
	extends CustomRecipe {

	public GoldenHead(@NonNull final NamespacedKey key) {
		super(key);
		final var item = new ItemStack(Material.GOLDEN_APPLE);
		item.editMeta(meta -> {
			meta.displayName(Component.text("Golden Head", NamedTextColor.GOLD));
			meta.setCustomModelData(312);
		});
		final var recipe = new ShapedRecipe(key, item);
		recipe.shape(
			"GGG",
			"GHG",
			"GGG"
		);
		recipe.setIngredient('G', Material.GOLD_INGOT);
		recipe.setIngredient('H', Material.PLAYER_HEAD);
		recipe(recipe);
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

		player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 4, 0));
		player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 2400, 0));

	}

}
