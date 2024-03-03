package io.github.carlosdiamon.espectraluhc.espectraluhc.loot;

import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.recipe.LootStructure;
import org.bukkit.NamespacedKey;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collection;

public interface LootManager {

	void addStructure(@NonNull LootStructure structure);

	@Nullable LootStructure structure(@NonNull final NamespacedKey key);

	void removeStructure(@NonNull LootStructure structure);

	@NonNull Collection<LootStructure> structures();

}
