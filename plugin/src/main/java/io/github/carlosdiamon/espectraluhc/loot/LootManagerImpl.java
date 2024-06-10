package io.github.carlosdiamon.espectraluhc.loot;

import io.github.carlosdiamon.espectraluhc.loot.recipe.LootStructure;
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
		structures.put(structure.key().asString(), structure);
		logger.info("[LootManager] Added loot structure {}.", structure.key());
	}

	@Override
	public @Nullable LootStructure structure(final @NonNull String key) {
		return structures.get(key);
	}

	@Override
	public void removeStructure(@NonNull final LootStructure structure) {
		structures.remove(structure.key().asString());
		logger.info("[LootManager] Removed loot structure {}.", structure.key());
	}

	@Override
	public @NonNull Collection<LootStructure> structures() {
		return structures.values();
	}
}
