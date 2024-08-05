package io.github.carlosdiamon.espectraluhc.chapter;

import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Chapter {

	private final int id;
	private final List<ItemStack> items;
	private final Map<PotionEffectType, PotionEffect> effects;
	private ChapterBorder border;

	public Chapter(
		final int chapterId,
		final List<ItemStack> items,
		final List<PotionEffect> effects,
		@Nullable final ChapterBorder border
	) {
		this.id = chapterId;
		this.items = new LinkedList<>(items);
		this.effects = new LinkedHashMap<>();
		effects.forEach(effect -> this.effects.put(effect.getType(), effect));
		this.border = border;
	}

	public Chapter(
		final int chapterId,
		@Nullable final ChapterBorder border
	) {
		this.id = chapterId;
		this.items = new LinkedList<>();
		this.effects = new LinkedHashMap<>();
		this.border = border;
	}

	public Chapter(final int chapterId) {
		this.id = chapterId;
		this.items = new LinkedList<>();
		this.effects = new LinkedHashMap<>();
		this.border = null;
	}

	public void addItem(@NotNull final ItemStack item) {
		items.add(item);
	}

	public boolean removeItem(@NotNull final ItemStack item) {
		return items.remove(item);
	}

	public int getId() {
		return id;
	}

	public void clearItems() {
		items.clear();
	}

	public void addEffect(@NotNull final PotionEffect effect) {
		effects.put(effect.getType(), effect);
	}

	public boolean removeEffect(@NotNull final PotionEffectType type) {
		return effects.remove(type) != null;
	}

	public void clearEffects() {
		effects.clear();
	}

	public @Nullable ChapterBorder border() {
		return border;
	}

	public void border(@Nullable final ChapterBorder border) {
		this.border = border;
	}

	public @NotNull Collection<ItemStack> items() {
		return items;
	}

	public @NotNull Collection<PotionEffect> effects() {
		return effects.values();
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;
		if (!(o instanceof final Chapter chapter))
			return false;
		return id == chapter.id;
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	public record ChapterBorder(
		int size,
		int seconds
	) {

	}

}
