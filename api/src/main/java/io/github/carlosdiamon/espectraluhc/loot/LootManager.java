package io.github.carlosdiamon.espectraluhc.loot;

import io.github.carlosdiamon.espectraluhc.loot.recipe.LootStructure;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface LootManager {

	void addStructure(@NotNull LootStructure structure);

	@Nullable LootStructure structure(@NotNull final String key);

	void removeStructure(@NotNull LootStructure structure);

	@NotNull Collection<LootStructure> structures();

}
