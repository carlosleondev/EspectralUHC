package io.github.carlosdiamon.espectraluhc.espectraluhc.player.event;

import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UhcPlayerInteractEvent extends Event {

	private static final HandlerList HANDLERS = new HandlerList();

	private final UhcPlayer uhcPlayer;
	private final Player player;
	private final Player playerInteract;
	private final UhcPlayer uhcInteract;

	public UhcPlayerInteractEvent(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@Nullable final UhcPlayer uhcInteract,
		@NotNull final Player playerInteract
	) {
		this.uhcPlayer = uhcPlayer;
		this.player = player;
		this.uhcInteract = uhcInteract;
		this.playerInteract = playerInteract;
	}

	public @NotNull UhcPlayer uhcPlayer() {
		return uhcPlayer;
	}

	public @NotNull Player player() {
		return player;
	}

	public @Nullable UhcPlayer uhcInteract() {
		return uhcInteract;
	}

	public @NotNull Player playerInteract() {
		return playerInteract;
	}

	@Override
	public @NotNull HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}

}
