package io.github.carlosdiamon.concurrent.thread;

import io.github.carlosdiamon.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameEndEvent;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Collectors;

public class GameThread
	implements Runnable {

	private Uhc uhc;
	private ChapterManager chapterManager;
	private UhcTeamStorage teamStorage;
	private int currentChapterTime;

	public GameThread(
		@NotNull final Uhc uhc,
		@NotNull final ChapterManager chapterManager,
		@NotNull final UhcTeamStorage teamStorage
	) {
		this.uhc = uhc;
		this.chapterManager = chapterManager;
		this.teamStorage = teamStorage;
		this.currentChapterTime = uhc.currentChapterTime();

	}

	@Override
	public void run() {
		if (currentChapterTime % chapterManager.chapterDuration() == 0) {
			chapterManager.applyChapter(uhc.currentChapter() + 1);
		}
		currentChapterTime++;
		uhc.currentChapterTime(currentChapterTime);

		final var teams = teamStorage.allTeams()
			                  .stream()
			                  .filter(UhcTeam::isLife)
			                  .collect(Collectors.toSet());

		if (teams.size() != 1) {
			return;
		}

		Bukkit.getPluginManager()
			.callEvent(new GameEndEvent(teams.stream()
				                            .findFirst()
				                            .orElse(null))
			);
	}
}
