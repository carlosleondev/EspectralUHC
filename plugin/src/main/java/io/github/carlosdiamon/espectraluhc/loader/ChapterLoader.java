package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.chapter.DefaultChapter;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import team.unnamed.inject.Inject;


public class ChapterLoader implements Loader {


	@Inject private DefaultChapter defaultChapter;
	@Inject private Uhc uhc;

	@Override
	public void load() {
		if (uhc.stage() != Stage.LOBBY) {
			return;
		}
		defaultChapter.loadChapters();
	}
}
