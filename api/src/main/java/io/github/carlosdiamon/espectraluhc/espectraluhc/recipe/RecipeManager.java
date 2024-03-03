package io.github.carlosdiamon.espectraluhc.espectraluhc.recipe;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface RecipeManager {

	void applyRecipes();
	void updateRecipes();

	@NotNull List<CustomRecipe> customRecipes();

	void addCustomRecipe(@NotNull final CustomRecipe recipe);

	void removeCustomRecipe(@NotNull final CustomRecipe recipe);


}
