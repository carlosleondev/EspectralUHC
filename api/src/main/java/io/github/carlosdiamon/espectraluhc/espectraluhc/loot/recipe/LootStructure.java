package io.github.carlosdiamon.espectraluhc.espectraluhc.loot.recipe;

import org.bukkit.NamespacedKey;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.Collection;

public interface LootStructure {

	@NonNull NamespacedKey key();

	@NonNull String name();

	@NonNull Collection<LootItem> loot();

	void addLoot(@NonNull final LootItem loot);

	LootItem getLoot(@NonNull final NamespacedKey key);

	void removeLoot(@NonNull final LootItem loot);

	void active(final boolean active);

	boolean isActive();

}
