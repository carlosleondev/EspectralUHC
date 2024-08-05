package io.github.carlosdiamon.espectraluhc.item;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public interface ItemManager {

	void addItem(@NotNull final CustomItem item);

	@Nullable CustomItem getItem(@NotNull final String identifier);

	void removeItem(@NotNull final String identifier);

	void clear();

	@NotNull Collection<CustomItem> items();

}
