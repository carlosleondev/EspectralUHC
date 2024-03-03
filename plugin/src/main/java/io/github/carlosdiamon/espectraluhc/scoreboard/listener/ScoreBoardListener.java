package io.github.carlosdiamon.espectraluhc.scoreboard.listener;

import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreboardManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import team.unnamed.inject.Inject;

public class ScoreBoardListener implements Listener {

	private final ScoreboardManager manager;
	private final Uhc uhc;

	@Inject
	public ScoreBoardListener(
		final ScoreboardManager manager,
		final Uhc uhc
	) {
		this.manager = manager;
		this.uhc = uhc;
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void playerConnection(final PlayerJoinEvent event) {
		manager.addPlayer(event.getPlayer(), uhc.stage().name().toLowerCase());
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void playerDisconnect(final PlayerQuitEvent event) {
		manager.removePlayer(event.getPlayer());
	}

}