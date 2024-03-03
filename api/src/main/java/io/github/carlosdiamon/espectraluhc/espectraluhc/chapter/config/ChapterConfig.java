package io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config;

import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PluginUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.List;

@ConfigSerializable
@SuppressWarnings({ "FieldMayBeFinal", "FieldCanBeLocal", "unused" })
public class ChapterConfig {

	@Comment("Seconds for the chapter duration. (menu)")
	private List<Integer> seconds = List.of(60, 180, 300, 600, 900, 1200, 1500, 1800);
	@Comment("chapter module.")
	private ChapterModule module = new ChapterModule();

	@Comment("The chapter where the border will start to shrink (ticks).")
	private List<ChapterBorder> border = List.of(
		new ChapterBorder(10, 2500, 120),
		new ChapterBorder(11, 100, 90),
		new ChapterBorder(12, 50, 90)
	);

	private List<Chapter> customChapters = List.of(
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

		@Comment("The chapter where the PvP is enabled.")
		@Setting(value = "default-pvp-chapter")
		private int defaultPvPChapter = 5;

		@Comment("The last episode is actually where the tie is reached, if the duration of the chapter is equal to or less than 20 minutes it becomes - 6 chapters.")
		private int finalChapter = 16;

		private int defaultHealthChapter = 6;

		public int defaultHealthChapter() {
			return defaultHealthChapter;
		}

		private Sound pvpChapterSound = Sound.BLOCK_ANVIL_HIT;

		private Sound announceChapterSound = Sound.ENTITY_EXPERIENCE_ORB_PICKUP;

		public int defaultDuration() {
			return defaultDuration;
		}

		public int defaultPvPChapter() {
			return defaultPvPChapter;
		}

		public int finalChapter() {
			return finalChapter;
		}

		public net.kyori.adventure.sound.Sound pvpChapterSound() {
			return PluginUtil.parseSound(pvpChapterSound.key(), 1, 1);
		}

		public net.kyori.adventure.sound.Sound announceChapterSound() {
			return PluginUtil.parseSound(announceChapterSound.key(), 1, 1);
		}
	}


	public List<Integer> seconds() {
		return seconds;
	}

	public List<ChapterBorder> border() {
		return border;
	}

	public List<Chapter> customChapters() {
		return customChapters;
	}

	public ChapterModule module() {
		return module;
	}

}
