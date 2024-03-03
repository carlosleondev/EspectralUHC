package io.github.carlosdiamon.espectraluhc.espectraluhc.player.event;

import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UhcPlayerDeathEvent extends Event {

	private static final HandlerList HANDLERS = new HandlerList();

	private final UhcPlayer uhcPlayer;
	private final Player player;
	private final Player damager;
	private final UhcPlayer uhcDamager;

	public UhcPlayerDeathEvent(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@Nullable final Player damager,
		@Nullable final UhcPlayer uhcDamager
	) {
		this.uhcPlayer = uhcPlayer;
		this.player = player;
		this.damager = damager;
		this.uhcDamager = uhcDamager;
	}

	public @NotNull UhcPlayer uhcPlayer() {
		return uhcPlayer;
	}

	public @NotNull Player player() {
		return player;
	}

	public @Nullable Player damager() {
		return damager;
	}

	public @Nullable UhcPlayer uhcDamager() {
		return uhcDamager;
	}

	@Override
	public @NotNull HandlerList getHandlers() {
		return HANDLERS;
	}

	public static HandlerList getHandlerList() {
		return HANDLERS;
	}

}
