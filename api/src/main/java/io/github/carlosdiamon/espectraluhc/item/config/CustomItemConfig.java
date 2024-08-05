package io.github.carlosdiamon.espectraluhc.item.config;

import io.github.carlosdiamon.espectraluhc.item.data.ItemData;
import org.bukkit.Material;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public class CustomItemConfig {

	public ItemData goldenHead =
		ItemData.builder()
			.addIngredient(Material.GOLD_INGOT)
			.addIngredient(Material.GOLD_INGOT)
			.addIngredient(Material.GOLD_INGOT)
			.addIngredient(Material.GOLD_INGOT)
			.addIngredient(Material.PLAYER_HEAD)
			.addIngredient(Material.GOLD_INGOT)
			.addIngredient(Material.GOLD_INGOT)
			.addIngredient(Material.GOLD_INGOT)
			.addIngredient(Material.GOLD_INGOT)
			.build();

	public ItemData superGapple =
		ItemData.builder()
			.setIngredient(1, Material.GOLD_BLOCK)
			.setIngredient(3, Material.GOLD_BLOCK)
			.setIngredient(4, Material.PLAYER_HEAD)
			.setIngredient(5, Material.GOLD_BLOCK)
			.setIngredient(7, Material.GOLD_BLOCK)
			.setEnable(false)
			.build();

	public ItemData goldenHead() {
		return goldenHead;
	}

	public ItemData superGapple() {
		return superGapple;
	}
}
