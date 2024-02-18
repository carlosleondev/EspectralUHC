package io.github.carlosdiamon.recipe;

import io.github.carlosdiamon.espectraluhc.recipe.CustomRecipe;
import io.github.carlosdiamon.espectraluhc.recipe.RecipeManager;
import io.github.carlosdiamon.listener.ListenerManager;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class RecipeManagerImpl implements RecipeManager {

	private final List<CustomRecipe> recipes;
	@Inject private ListenerManager listenerManager;
	@Inject private Logger logger;

	public RecipeManagerImpl() {
		this.recipes = new ArrayList<>();
	}

	@Override
	public void applyRecipes() {
		for (final var custom : recipes) {
			if (custom.isEnable()) {
				Bukkit.addRecipe(custom.recipe());
				listenerManager.load(custom);
				logger.info("Added recipe: {}", custom.key());
			}
		}
	}

	@Override
	public void updateRecipes() {
		for (final var custom : recipes) {
			listenerManager.unload(custom);
			if (custom.isEnable()) {
				Bukkit.addRecipe(custom.recipe());
				listenerManager.load(custom);
			} else {
				Bukkit.removeRecipe(custom.key(), true);
			}
		}
		logger.info("Updated recipes");
	}

	@Override
	public @NotNull List<CustomRecipe> customRecipes() {
		return recipes;
	}

	@Override
	public void addCustomRecipe(final @NotNull CustomRecipe recipe) {
		if (recipes.contains(recipe)) {
			logger.error("Recipe {} already exists", recipe.key().getKey());
		}
		recipes.add(recipe);
	}

	@Override
	public void removeCustomRecipe(final @NotNull CustomRecipe recipe) {
		if (recipes.contains(recipe)) {
			logger.error("Recipe {} not exists", recipe.key().getKey());
		}
		recipes.remove(recipe);
	}
}
