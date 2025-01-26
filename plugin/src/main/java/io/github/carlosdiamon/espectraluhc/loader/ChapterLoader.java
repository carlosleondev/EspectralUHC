package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.chapter.config.DefaultChapterConfig;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import team.unnamed.inject.Inject;


public class ChapterLoader implements Loader {


	@Inject private ConfigHandler<DefaultChapterConfig> defaults;
	@Inject private ChapterManager manager;
	@Inject private Uhc uhc;

	@Override
	public void load() {
		if (uhc.stage() != Stage.LOBBY) {
			return;
		}

		defaults.get().getChapters().forEach(manager::addChapter);
	}
}
