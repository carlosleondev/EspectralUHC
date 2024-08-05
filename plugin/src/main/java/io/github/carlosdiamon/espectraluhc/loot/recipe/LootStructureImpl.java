package io.github.carlosdiamon.espectraluhc.loot.recipe;

import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class LootStructureImpl implements LootStructure {

	private final NamespacedKey key;
	private final String name;
	private final Map<String, LootItem> loot;
	private boolean active;

	public LootStructureImpl(@NotNull final NamespacedKey key) {
		this(key, "loot-unnamed", true);
	}

	public LootStructureImpl(
		final NamespacedKey key,
		final String name,
		final boolean active
	) {
		this.key = key;
		this.name = name;
		this.loot = new HashMap<>();
		this.active = active;
	}

	@Override
	public @NotNull NamespacedKey key() {
		return key;
	}

	@Override
	public @NotNull String name() {
		return name;
	}

	@Override
	public @NotNull Collection<LootItem> loot() {
		return loot.values();
	}

	@Override
	public void addLoot(@NotNull final LootItem loot) {
		this.loot.put(loot.key().getKey(), loot);
	}

	@Override
	public LootItem getLoot(@NotNull final NamespacedKey key) {
		return loot.get(key.getKey());
	}

	@Override
	public void removeLoot(@NotNull final LootItem loot) {
		this.loot.remove(loot.key().getKey());
	}

	@Override
	public void active(final boolean active) {
		this.active = active;
	}

	@Override
	public boolean isActive() {
		return active;
	}

}
