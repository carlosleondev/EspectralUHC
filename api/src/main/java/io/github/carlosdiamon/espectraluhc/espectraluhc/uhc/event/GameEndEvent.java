package io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GameEndEvent extends Event {

	private static final HandlerList HANDLER_LIST = new HandlerList();

	private UhcTeam team;

	public GameEndEvent(@Nullable final UhcTeam team) {
		this.team = team;
	}

	public UhcTeam team() {
		return team;
	}

	public void team(final UhcTeam team) {
		this.team = team;
	}

	@Override
	public @NotNull HandlerList getHandlers() {
		return HANDLER_LIST;
	}

	public static HandlerList getHandlerList() {
		return HANDLER_LIST;
	}

}
