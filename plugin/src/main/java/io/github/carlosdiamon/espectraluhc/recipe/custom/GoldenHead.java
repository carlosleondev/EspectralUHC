package io.github.carlosdiamon.espectraluhc.recipe.custom;

import io.github.carlosdiamon.espectraluhc.espectraluhc.recipe.CustomRecipe;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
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

}
