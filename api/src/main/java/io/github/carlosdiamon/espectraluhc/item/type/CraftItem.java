package io.github.carlosdiamon.espectraluhc.item.type;

import io.github.carlosdiamon.espectraluhc.config.CustomItemProvider;
import io.github.carlosdiamon.espectraluhc.item.action.ItemAction;
import io.github.carlosdiamon.espectraluhc.item.data.ItemData;
import io.github.carlosdiamon.espectraluhc.item.exception.RecipeException;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CraftItem extends InteractionItem {

	public static final String KEY_RECIPE = "recipe/%s";

	private final NamespacedKey key;
	private final ItemData data;

	public CraftItem(
		@NotNull final String identifier,
		@NotNull final CustomItemProvider provider,
		@NotNull final ItemData data,
		@Nullable final ItemAction action
	) {
		super(identifier, provider, action);
		this.data = data;
		this.key = new NamespacedKey("espectral-uhc", KEY_RECIPE.formatted(identifier));
	}

	public @NotNull ShapedRecipe recipe() {
		final var ingredients = data.ingredients();

		if (ingredients.length == 0) {
			throw new RecipeException("The recipe could not be obtained as it does not contain any ingredients.");
		}

		final var item = provider.build(null);

		item.editMeta(meta -> meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, getIdentifier()));

		final char[] slots = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i'};

		final var shaped = new ShapedRecipe(key, item);
		shaped.shape("abc", "def", "ghi");
		for (int i = 0; i < ingredients.length; i++) {
			final var ingredient = ingredients[i];
			if (ingredient == null) {
				continue;
			}
			shaped.setIngredient(slots[i], ingredient.getItemStack());
		}

		return shaped;
	}

	public @NotNull NamespacedKey key() {
		return key;
	}

	public @NotNull ItemData data() {
		return data;
	}
}
