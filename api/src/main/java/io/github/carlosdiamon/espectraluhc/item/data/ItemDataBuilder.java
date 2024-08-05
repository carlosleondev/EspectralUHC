package io.github.carlosdiamon.espectraluhc.item.data;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

public class ItemDataBuilder {
	private int current;
	private final ItemData data;

	public ItemDataBuilder() {
		this.data = new ItemData();
		this.current = 0;
	}

	public ItemDataBuilder addIngredient(@NotNull final Material material) {
		data.addIngredient(current, new ItemData.ItemMaterial(material, 1));
		current++;
		return this;
	}

	public ItemDataBuilder setIngredient(
		final int slot,
		@NotNull final Material material
	) {
		data.addIngredient(slot, new ItemData.ItemMaterial(material, 1));
		this.current = slot;
		return this;
	}

	public ItemDataBuilder addIngredient(@NotNull final ItemData.ItemMaterial material) {
		data.addIngredient(current, material);
		current++;
		return this;
	}

	public ItemDataBuilder setEnable(final boolean enable) {
		data.enable(enable);
		return this;
	}

	public @NotNull ItemData build() {
		return data;
	}

}
