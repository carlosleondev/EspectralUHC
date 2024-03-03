package io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class GameStartedEvent
	extends Event implements Cancellable {
	private static final HandlerList HANDLER_LIST = new HandlerList();
	private Set<Player> players;

	private boolean cancel;

	public GameStartedEvent(@NotNull final Collection<? extends Player> players) {
		this.players = new HashSet<>(players);
	}

	public Set<Player> players() {
		return players;
	}

	public void players(final Set<Player> players) {
		this.players = players;
	}

	@Override
	public @NotNull HandlerList getHandlers() {
		return HANDLER_LIST;
	}

	public static HandlerList getHandlerList() {
		return HANDLER_LIST;
	}

	@Override
	public boolean isCancelled() {
		return cancel;
	}

	@Override
	public void setCancelled(final boolean cancel) {
		this.cancel = cancel;
	}
}
