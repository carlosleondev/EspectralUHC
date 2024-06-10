package io.github.carlosdiamon.espectraluhc.uhc.event;

import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Event called when the game ends
 */
public class GameEndEvent extends Event {

	private static final HandlerList HANDLER_LIST = new HandlerList();
	private final UhcTeam winner;

	/**
	 * Create a new GameEndEvent with the given winner
	 * @param winner the winner of the game, or null if it's a tie.
	 */
	public GameEndEvent(@Nullable final UhcTeam winner) {
		this.winner = winner;
	}

	public GameEndEvent() {
		this(null);
	}

	public @Nullable UhcTeam winner() {
		return winner;
	}

	@Override
	public @NotNull HandlerList getHandlers() {
		return HANDLER_LIST;
	}

	public static HandlerList getHandlerList() {
		return HANDLER_LIST;
	}
}
