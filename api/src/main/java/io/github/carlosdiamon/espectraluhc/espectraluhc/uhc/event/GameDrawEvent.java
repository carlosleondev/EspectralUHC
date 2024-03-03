package io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event;

import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GameDrawEvent extends Event {

	private static final HandlerList HANDLER_LIST = new HandlerList();

	private List<UhcPlayer> winners;

	public GameDrawEvent(List<UhcPlayer> winners) {
		this.winners = winners;
	}

	public List<UhcPlayer> getWinners() {
		return winners;
	}
	@Override
	public @NotNull HandlerList getHandlers() {
		return HANDLER_LIST;
	}

	public static HandlerList getHandlerList() {
		return HANDLER_LIST;
	}

}
