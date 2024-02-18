package io.github.carlosdiamon.uhc.setting;

import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.uhc.setting.option.GameOption;
import net.kyori.adventure.sound.Sound;
import team.unnamed.inject.Inject;

import java.util.ArrayList;
import java.util.stream.IntStream;

public class ChapterSetting {

	private final ConfigHandler<ChapterConfig> configHandler;
	private GameOption<Integer> pvpChapter;
	private GameOption<Integer> doubleHealthChapter;
	private GameOption<Integer> durationChapter;

	@Inject
	public ChapterSetting(ConfigHandler<ChapterConfig> configHandler) {
		this.configHandler = configHandler;
		final var conf = configHandler.get();
		final var chapters = new ArrayList<>(IntStream.rangeClosed(1, finalChapter())
			                                     .boxed()
			                                     .toList());

		this.pvpChapter = new GameOption<>(chapters, conf.getModule().defaultPvPChapter());
		this.durationChapter = new GameOption<>(conf.seconds(), conf.getModule().defaultDuration());
		chapters.add(-1);
		this.doubleHealthChapter = new GameOption<>(chapters, conf.getModule().defaultDoubleHealth());
	}

	public ConfigHandler<ChapterConfig> configHandler() {
		return configHandler;
	}

	public GameOption<Integer> pvpChapter() {
		return pvpChapter;
	}

	public GameOption<Integer> doubleHealthChapter() {
		return doubleHealthChapter;
	}

	public GameOption<Integer> durationChapter() {
		return durationChapter;
	}

	public int finalChapter() {
		return configHandler.get().getModule().finalChapter();
	}

	public Sound pvpSound() {
		final var bukkitSound = configHandler.get().getModule().pvpChapterSound();
		if (bukkitSound == null) {
			return null;
		}

		return Sound.sound(bukkitSound.key(), Sound.Source.AMBIENT, 1f, 1f);
	}

}
