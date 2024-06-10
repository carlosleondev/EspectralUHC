package io.github.carlosdiamon.espectraluhc.loot.recipe;

import org.bukkit.NamespacedKey;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class LootStructureImpl implements LootStructure {

	private final NamespacedKey key;
	private final String name;
	private final Map<String, LootItem> loot;
	private boolean active;
	public LootStructureImpl(@NonNull final NamespacedKey key) {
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
	public @NonNull NamespacedKey key() {
		return key;
	}

	@Override
	public @NonNull String name() {
		return name;
	}

	@Override
	public @NonNull Collection<LootItem> loot() {
		return loot.values();
	}

	@Override
	public void addLoot(final @NonNull LootItem loot) {
		this.loot.put(loot.key().getKey(), loot);
	}

	@Override
	public LootItem getLoot(final @NonNull NamespacedKey key) {
		return loot.get(key.getKey());
	}

	@Override
	public void removeLoot(final @NonNull LootItem loot) {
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

	@Override
	public @NotNull String id() {
		return name;
	}
}
