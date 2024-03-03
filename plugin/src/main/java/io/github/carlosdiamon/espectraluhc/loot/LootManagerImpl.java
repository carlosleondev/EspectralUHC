package io.github.carlosdiamon.espectraluhc.loot;

import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.LootManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.recipe.LootStructure;
import org.bukkit.NamespacedKey;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class LootManagerImpl implements LootManager {

	@Inject private Logger logger;

	private final Map<String, LootStructure> structures;

	public LootManagerImpl() {
		this.structures = new HashMap<>();
	}

	@Override
	public void addStructure(@NonNull final LootStructure structure) {
		structures.put(structure.key().getKey(), structure);
		logger.info("[LootManager] Added loot structure {}.", structure.key());
	}

	@Override
	public @Nullable LootStructure structure(final @NonNull NamespacedKey key) {
		return structures.get(key.getKey());
	}

	@Override
	public void removeStructure(@NonNull final LootStructure structure) {
		structures.remove(structure.key().getKey());
		logger.info("[LootManager] Removed loot structure {}.", structure.key());
	}

	@Override
	public @NonNull Collection<LootStructure> structures() {
		return structures.values();
	}
}
