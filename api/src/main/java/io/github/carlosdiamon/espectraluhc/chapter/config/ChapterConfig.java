package io.github.carlosdiamon.espectraluhc.chapter.config;

import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import net.kyori.adventure.sound.Sound;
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

	@ConfigSerializable
	public static class ChapterModule {
		@Comment("Default duration for the chapter in seconds.")
		private int defaultDuration = 1800;

		@Comment("Maximum chapters that the player may not encounter in the game.")
		private int maxChapterSkip = 4;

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

		public int maxChapterSkip() {
			return maxChapterSkip;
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

	public ChapterModule module() {
		return module;
	}

}
