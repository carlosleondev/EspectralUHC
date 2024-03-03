package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.espectraluhc.loader.Loader;
import io.github.carlosdiamon.espectraluhc.espectraluhc.recipe.RecipeManager;
import io.github.carlosdiamon.espectraluhc.recipe.custom.GoldenHead;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

public class RecipeLoader implements Loader {

	@Inject private RecipeManager recipeManager;
	@Inject private Plugin plugin;
	@Inject private Logger logger;
	@Override
	public void load() {
		recipeManager.addCustomRecipe(new GoldenHead(new NamespacedKey(plugin, "golden_head")));
		recipeManager.applyRecipes();
		logger.info("[RecipeManager] Loaded recipe: golden_head"); // TODO: NO HARDCODE
	}

	@Override
	public void unload() {
		recipeManager.customRecipes().forEach(recipe -> {
			Bukkit.removeRecipe(recipe.key());
			logger.info("[RecipeManager] Removed recipe: {}", recipe.key());
		});
	}
}
