package io.github.carlosdiamon.espectraluhc.chapter;

import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.ArrayList;
import java.util.List;

@ConfigSerializable
public class Chapter {

	private final int chapterId;
	private final List<PotionEffect> effects;
	private List<ItemStack> items;
	private ChapterBorder border;

	public Chapter(
		final int chapterId,
		final List<ItemStack> items,
		final List<PotionEffect> effects
	) {
		this.chapterId = chapterId;
		this.items = items;
		this.effects = effects;
		this.border = null;
	}

	public Chapter(
		final int chapterId,
		final ChapterBorder border
	) {
		this.chapterId = chapterId;
		this.border = border;
		this.items = new ArrayList<>();
		this.effects = new ArrayList<>();
	}

	public Chapter(
		final int chapterId,
		final List<ItemStack> items
	) {
		this.chapterId = chapterId;
		this.items = items;
		this.effects = new ArrayList<>();
		this.border = null;
	}

	public Chapter() {
		this.chapterId = -1;
		this.items = new ArrayList<>();
		this.effects = new ArrayList<>();
		this.border = null;
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof Chapter chapter)) return false;
		return chapter.chapterId() == this.chapterId();
	}

	@Override
	public String toString() {
		return String.valueOf(chapterId);
	}

	public int chapterId() {
		return chapterId;
	}

	public List<ItemStack> items() {
		return items;
	}

	public void items(@NotNull final List<ItemStack> items) {
		this.items = items;
	}

	public List<PotionEffect> effects() {
		return effects;
	}

	public ChapterBorder border() {
		return border;
	}

	public ChapterBorder border(final ChapterBorder border) {
		this.border = border;
		return border;
	}

	@ConfigSerializable
	public record ChapterBorder(
		int borderSize,
		int seconds
	) {
	}
}
