package io.github.carlosdiamon.espectraluhc.espectraluhc.chapter;

import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.ArrayList;
import java.util.List;

@ConfigSerializable
public class Chapter {

	private final int chapterId;
	private List<ItemStack> items;
	private List<PotionEffect> effects;

	public Chapter(
		final int chapterId,
		final List<ItemStack> items,
		final List<PotionEffect> effects
	) {
		this.chapterId = chapterId;
		this.items = items;
		this.effects = effects;
	}

	public Chapter(
		final int chapterId,
		final List<ItemStack> items
	) {
		this.chapterId = chapterId;
		this.items = items;
		this.effects = new ArrayList<>();
	}

	public Chapter(
		final int chapterId,
		final Sound sound
	) {
		this.chapterId = chapterId;
		this.items = new ArrayList<>();
		this.effects = new ArrayList<>();
	}

	public Chapter() {
		this.chapterId = -1;
		this.items = new ArrayList<>();
		this.effects = new ArrayList<>();
	}


	@Override
	public boolean equals(final Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof Chapter chapter)) return false;
		return chapter.chapterId() == this.chapterId();
	}

	public int chapterId() {
		return chapterId;
	}

	public List<ItemStack> items() {
		return items;
	}

	public List<PotionEffect> effects() {
		return effects;
	}

	public void items(final List<ItemStack> items) {
		this.items = items;
	}

	public void effects(final List<PotionEffect> effects) {
		this.effects = effects;
	}

}
