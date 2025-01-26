package io.github.carlosdiamon.espectraluhc.chapter;

import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.*;

@ConfigSerializable
public class Chapter {

	private final int id;
	private List<ItemStack> items;
	private Set<PotionEffect> effects;
	private ChapterBorder border;

	public Chapter(
		final int chapterId,
		final List<ItemStack> items,
		final List<PotionEffect> effects,
		@Nullable final ChapterBorder border
	) {
		this.id = chapterId;
		this.items = new LinkedList<>(items);
		this.effects = new HashSet<>(effects);
		this.border = border;
	}

	public Chapter(
		final int chapterId,
		final List<ItemStack> items
	) {
		this.id = chapterId;
		this.items = new LinkedList<>(items);
		this.effects = new HashSet<>();
		this.border = null;
	}

	public Chapter(
		final int chapterId,
		@Nullable final ChapterBorder border
	) {
		this.id = chapterId;
		this.items = new LinkedList<>();
		this.effects = new HashSet<>();
		this.border = border;
	}

	public Chapter(final int chapterId) {
		this.id = chapterId;
		this.items = new LinkedList<>();
		this.effects = new HashSet<>();
		this.border = null;
	}

	public Chapter() {
		this.id = -1;
		this.items = new LinkedList<>();
		this.effects = new HashSet<>();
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
		effects.add(effect);
	}

	public boolean removeEffect(@NotNull final PotionEffectType type) {
		for (final PotionEffect effect : effects) {
			if (effect.getType() == type) {
				return effects.remove(effect);
			}
		}
		return false;
	}

	public void setItems(final List<ItemStack> items) {
		this.items = items;
	}

	public void setEffects(final Set<PotionEffect> effects) {
		this.effects = effects;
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
		return effects;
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

	@ConfigSerializable
	public record ChapterBorder(
		int size,
		int seconds
	) {

	}

}
