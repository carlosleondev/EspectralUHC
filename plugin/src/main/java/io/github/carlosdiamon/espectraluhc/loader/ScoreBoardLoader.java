package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreboardManager;
import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardConfig;
import net.megavex.scoreboardlibrary.api.ScoreboardLibrary;
import team.unnamed.inject.Inject;

public class ScoreBoardLoader implements Loader{

	@Inject private ScoreboardLibrary library;
	@Inject private ScoreboardManager scoreboardManager;
	@Inject private ConfigHandler<BoardConfig> configHandler;

	@Override
	public void load() {
		final var templates = configHandler.get().scoreboards();
		templates.forEach(scoreboardManager::registerTemplate);
	}

	@Override
	public void unload() {
		scoreboardManager.clear();
		library.close();
	}
}
