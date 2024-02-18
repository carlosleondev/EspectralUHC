package io.github.carlosdiamon.espectraluhc.chapter.config;

import io.github.carlosdiamon.espectraluhc.chapter.Chapter;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.List;
import java.util.Set;

@ConfigSerializable
@SuppressWarnings({ "FieldMayBeFinal", "FieldCanBeLocal", "unused" })
public class ChapterConfig {

	@Comment("Seconds for the chapter duration.")
	private Set<Integer> seconds = Set.of(60, 180, 300, 600, 900, 1200, 1500, 1800);

	@Comment("chapter module")
	public ChapterModule module = new ChapterModule();

	@Comment("The chapter where the border will start to shrink (ticks).")
	private List<ChapterBorder> border = List.of(
		new ChapterBorder(10, 2500, 2400),
		new ChapterBorder(11, 100, 20 * 90),
		new ChapterBorder(12, 50, 20 * 90)
	);

	private Set<Chapter> customChapters = Set.of(
		new Chapter(
			1,
			List.of(
				new ItemStack(Material.BUNDLE),
				new ItemStack(Material.BIRCH_BOAT)
			)
		),
		new Chapter(
			8,
			List.of(new ItemStack(Material.BLUE_SHULKER_BOX))
		)
	);

	@ConfigSerializable
	public static class ChapterModule {
		@Comment("Default duration for the chapter in seconds.")
		private int defaultDuration = 1800;
		private int defaultPvPChapter = 5;
		private int finalChapter = 12;
		private int defaultDoubleHealth = 8;

		private Sound pvpChapterSound = Sound.BLOCK_ANVIL_HIT;

		public int defaultDuration() {
			return defaultDuration;
		}

		public int defaultPvPChapter() {
			return defaultPvPChapter;
		}

		public int defaultDoubleHealth() {
			return defaultDoubleHealth;
		}

		public int finalChapter() {
			return finalChapter;
		}

		public Sound pvpChapterSound() {
			return pvpChapterSound;
		}
	}


	public Set<Integer> seconds() {
		return seconds;
	}

	public List<ChapterBorder> border() {
		return border;
	}

	public Set<Chapter> customChapters() {
		return customChapters;
	}

	public ChapterModule getModule() {
		return module;
	}

}
