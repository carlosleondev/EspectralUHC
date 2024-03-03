package io.github.carlosdiamon.espectraluhc.espectraluhc.loot.recipe;

import org.bukkit.NamespacedKey;

public record LootItem(
	NamespacedKey key,
	int min,
	int max,
	boolean add
) {
	@Override
	public String toString() {
		return "LootItem{" +
		       "key=" + key +
		       ", min=" + min +
		       ", max=" + max +
		       ", add=" + add +
		       '}';
	}
}
