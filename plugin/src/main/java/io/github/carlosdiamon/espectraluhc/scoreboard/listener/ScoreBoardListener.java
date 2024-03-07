package io.github.carlosdiamon.espectraluhc.scoreboard.listener;

import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreboardManager;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import team.unnamed.inject.Inject;

public class ScoreBoardListener implements Listener {

	@Inject private ScoreboardManager manager;
	@Inject private Uhc uhc;


	@EventHandler(priority = EventPriority.HIGHEST)
	public void playerConnection(final PlayerJoinEvent event) {
		manager.assignBoard(event.getPlayer(), uhc.stage().name().toLowerCase());
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void playerDisconnect(final PlayerQuitEvent event) {
		manager.disableBoard(event.getPlayer());
	}

}