package io.github.carlosdiamon.espectraluhc.item.data;

import io.github.carlosdiamon.espectraluhc.item.exception.RecipeException;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public class ItemData {

	private final ItemMaterial[] ingredients;
	private boolean enable;

	public ItemData() {
		this.ingredients = new ItemMaterial[9];
		this.enable = true;
	}

	public static ItemDataBuilder builder() {
		return new ItemDataBuilder();
	}

	public void addIngredient(
		final int slot,
		final ItemMaterial ingredient
	) {
		if (slot < 0 || slot > ingredients.length - 1) {
			throw new RecipeException("Illegal Slot "+ slot +" in the recipe.");
		}

		this.ingredients[slot] = ingredient;
	}

	public @NotNull ItemMaterial[] ingredients() {
		return ingredients;
	}

	public boolean isEnable() {
		return enable;
	}

	public void enable(final boolean enable) {
		this.enable = enable;
	}
	public record ItemMaterial(
		Material material,
		int amount
	) {
		public static ItemMaterial EMPTY = new ItemMaterial(Material.AIR, 0);

		public @NotNull ItemStack getItemStack() {
			return new ItemStack(material, amount);
		}

	}

}
