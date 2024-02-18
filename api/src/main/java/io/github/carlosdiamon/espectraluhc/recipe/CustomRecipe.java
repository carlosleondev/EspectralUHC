package io.github.carlosdiamon.espectraluhc.recipe;

import org.bukkit.NamespacedKey;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class CustomRecipe implements Listener {

	private final NamespacedKey key;
	private Recipe recipe;
	private boolean enable = true;

	public CustomRecipe(final NamespacedKey key) {
		this.key = key;
	}

	public @NotNull Recipe recipe() {
		return recipe;
	}

	public void recipe(@NotNull final Recipe recipe) {
		this.recipe = recipe;
	}

	public void enable(final boolean enable) {
		this.enable = enable;
	}

	public boolean isEnable() {
		return enable;
	}

	public NamespacedKey key() {
		return key;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		CustomRecipe that = (CustomRecipe) o;
		return Objects.equals(key, that.key);
	}

	@Override
	public int hashCode() {
		return Objects.hash(key);
	}
}
