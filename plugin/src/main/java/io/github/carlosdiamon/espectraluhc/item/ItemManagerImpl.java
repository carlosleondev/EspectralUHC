package io.github.carlosdiamon.espectraluhc.item;

import io.github.carlosdiamon.espectraluhc.item.exception.RecipeException;
import io.github.carlosdiamon.espectraluhc.item.type.CraftItem;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class ItemManagerImpl implements ItemManager {

	private final Map<String, CustomItem> items;

	@Inject private Logger logger;

	public ItemManagerImpl() {
		this.items = new HashMap<>();
	}

	@Override
	public void addItem(final @NotNull CustomItem item) {
		final var identifier = item.getIdentifier();
		if (items.containsKey(identifier)) {
			logger.error("[ItemManager] The item \"{}\" is already registered.", identifier);
			return;
		}

		items.put(identifier, item);
		if (item instanceof CraftItem craft) {
			try {
				Bukkit.addRecipe(craft.recipe());
			} catch (final RecipeException ex) {
				logger.error("[ItemManager] The recipe \"{}\" could not be added to the server.", identifier, ex);
			}
		}
	}

	@Override
	public @Nullable CustomItem getItem(final @NotNull String identifier) {
		return items.get(identifier);
	}

	@Override
	public void removeItem(final @NotNull String identifier) {
		if (!items.containsKey(identifier)) {
			logger.error("The id item \"{}\" is not registered", identifier);
			return;
		}

		final var item = items.remove(identifier);
		if (item instanceof CraftItem craft) {
			Bukkit.removeRecipe(craft.key());
		}
	}

	@Override
	public void clear() {
		for (CustomItem item : items.values()) {
			if (item instanceof CraftItem craft) {
				Bukkit.removeRecipe(craft.key());
			}
		}
		items.clear();
		logger.info("[ItemManager] All items have been cleared.");
	}


	@Override
	public @NotNull Collection<CustomItem> items() {
		return items.values();
	}
}
