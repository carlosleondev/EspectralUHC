package io.github.carlosdiamon.espectraluhc.player.event;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UhcPlayerDeathEvent extends Event {

	private static final HandlerList HANDLERS = new HandlerList();

	private final UhcPlayer uhcPlayer;
	private final OfflinePlayer player;
	private final OfflinePlayer damager;
	private final UhcPlayer uhcDamager;

	public UhcPlayerDeathEvent(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final OfflinePlayer player,
		@Nullable final OfflinePlayer damager,
		@Nullable final UhcPlayer uhcDamager
	) {
		this.uhcPlayer = uhcPlayer;
		this.player = player;
		this.damager = damager;
		this.uhcDamager = uhcDamager;
	}

	public UhcPlayerDeathEvent(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final OfflinePlayer player
	) {
		this(uhcPlayer, player, null, null);
	}

	public @NotNull UhcPlayer uhcPlayer() {
		return uhcPlayer;
	}

	public @NotNull OfflinePlayer player() {
		return player;
	}

	public @Nullable OfflinePlayer damager() {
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
