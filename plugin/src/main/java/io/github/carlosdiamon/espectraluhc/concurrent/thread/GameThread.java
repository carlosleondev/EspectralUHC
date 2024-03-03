package io.github.carlosdiamon.espectraluhc.concurrent.thread;

import io.github.carlosdiamon.espectraluhc.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event.GameDrawEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event.GameEndEvent;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class GameThread
	extends BukkitRunnable {

	@Inject private Uhc uhc;
	@Inject private ChapterManager chapterManager;
	@Inject private UhcTeamStorage teamStorage;

	@Override
	public void run() {
		if (uhc.currentChapterTime() % uhc.durationChapter() == 0) {
			chapterManager.applyChapter(uhc.currentChapter() + 1);
		}
		uhc.incrementCurrentChapterTime();


		if (uhc.aliveTeams() > 1) {
			return;
		}

		final var teams = teamStorage.aliveTeams();

		if (teams.isEmpty()) {
			Bukkit.getPluginManager().callEvent(new GameDrawEvent(null));
		} else {
			final var optional = teams.stream().findFirst();

			optional.ifPresent(team -> Bukkit.getPluginManager().callEvent(new GameEndEvent(team)));
		}

		cancel();
	}
}
