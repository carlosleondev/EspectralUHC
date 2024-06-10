package io.github.carlosdiamon.espectraluhc.chapter.config;

import io.github.carlosdiamon.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Material;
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
	private List<Chapter> customChapters = List.of(
		new Chapter(1, List.of(new ItemStack(Material.BUNDLE), new ItemStack(Material.BIRCH_BOAT))),
		new Chapter(8, List.of(new ItemStack(Material.BLUE_SHULKER_BOX))),
		new Chapter(10, new Chapter.ChapterBorder(200, 60 * 2)),
		new Chapter(11, new Chapter.ChapterBorder(100, 90)),
		new Chapter(12, new Chapter.ChapterBorder(50, 90))
	);

	@ConfigSerializable
	public static class ChapterModule {
		@Comment("Default duration for the chapter in seconds.")
		private int defaultDuration = 1800;

		@Comment("The chapter where the PvP is enabled.")
		@Setting(value = "default-pvp-chapter")
		private int defaultPvPChapter = 5;

		@Comment("The last episode is actually where the tie is reached, if the duration of the chapter is equal to or less than 20 minutes it becomes - 3 chapters.")
		private int finalChapter = 16;

		private int defaultHealthChapter = 6;

		private boolean drawChapter = true;

		public int defaultHealthChapter() {
			return defaultHealthChapter;
		}

		private Sound pvpChapterSound = PluginUtil.parseSound(org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP.key(), 100f, 0f);

		private Sound announceChapterSound = PluginUtil.parseSound(org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP.key(), 100f, 0f);

		public Sound pvpChapterSound() {
			return pvpChapterSound;
		}

		public Sound announceChapterSound() {
			return announceChapterSound;
		}

		public int defaultDuration() {
			return defaultDuration;
		}

		public int defaultPvPChapter() {
			return defaultPvPChapter;
		}

		public int finalChapter() {
			return finalChapter;
		}

		public boolean drawChapter() {
			return drawChapter;
		}

	}

	public List<Integer> seconds() {
		return seconds;
	}

	public List<Chapter> customChapters() {
		return customChapters;
	}

	public ChapterModule module() {
		return module;
	}

}
