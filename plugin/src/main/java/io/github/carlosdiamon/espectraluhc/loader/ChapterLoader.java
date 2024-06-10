package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import team.unnamed.inject.Inject;

public class ChapterLoader implements Loader {

	@Inject private ChapterManager chapterManager;
	@Inject private ConfigHandler<ChapterConfig> configHandler;
	@Inject private Uhc uhc;
	@Override
	public void load() {
		if (uhc.stage() != Stage.LOBBY) {
			return;
		}

		final var config = configHandler.get();

		final var chapters = config.customChapters();
		chapters.forEach(chapterManager::addChapter);
	}
}
