package io.github.carlosdiamon.espectraluhc.concurrent.thread;

import io.github.carlosdiamon.espectraluhc.chapter.ChapterHandle;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.player.event.UhcPlayerDeathEvent;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameEndEvent;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class GameThread
	extends BukkitRunnable {

	@Inject private Uhc uhc;
	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private ChapterHandle chapterHandle;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;

	@Override
	public void run() {
		if (uhc.currentChapterTime() % uhc.durationChapter() == 0) {
			validate();
			chapterHandle.applyChapter(uhc.currentChapter() + 1);
		}

		uhc.incrementCurrentChapterTime();
		if (uhc.aliveTeams() > 1) {
			return;
		}

		final var team = teamStorage.aliveTeams().stream()
			                 .findFirst()
			                 .orElse(null);

		Bukkit.getPluginManager().callEvent(new GameEndEvent(team));
		cancel();
	}

	private void validate() {
		final var livePlayers = playerStorage.alivePlayers();
		final var config = configHandler.get();
		for (final var uhcPlayer : livePlayers) {
			if (uhcPlayer.isOnline()) {
				uhcPlayer.skipChapter(0);
				continue;
			}

			uhcPlayer.incrementSkipChapter();
			if (uhcPlayer.skipChapter() >= config.mindChapterSkip()) {
				Bukkit.getPluginManager().callEvent(new UhcPlayerDeathEvent(uhcPlayer, Bukkit.getOfflinePlayer(uhcPlayer.uniqueId())));
			}

		}
	}
}
