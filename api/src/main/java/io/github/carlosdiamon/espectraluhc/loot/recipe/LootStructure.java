package io.github.carlosdiamon.espectraluhc.loot.recipe;

import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface LootStructure {

	@NotNull NamespacedKey key();

	@NotNull String name();

	@NotNull Collection<LootItem> loot();

	void addLoot(@NotNull final LootItem loot);

	LootItem getLoot(@NotNull final NamespacedKey key);

	void removeLoot(@NotNull final LootItem loot);

	void active(final boolean active);

	boolean isActive();

}
