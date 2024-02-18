package io.github.carlosdiamon.espectraluhc.team.event;

import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class DeathTeamEvent extends Event {

	private static final HandlerList HANDLER_LIST = new HandlerList();

	private UhcTeam team;
	public DeathTeamEvent(final UhcTeam team) {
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
