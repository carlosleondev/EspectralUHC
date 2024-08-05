package io.github.carlosdiamon.espectraluhc.item;

import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

public interface CustomItem {

	NamespacedKey KEY = new NamespacedKey("espectral-uhc", "custom-item");

	static CustomItemBuilder builder(@NotNull final String identifier) {
		return new CustomItemBuilder(identifier);
	}

	@NotNull String getIdentifier();

}
