package io.github.carlosdiamon.espectraluhc.espectraluhc.util;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.NotNull;

public final class TeleportUtil {

	public static void teleportPlayer(
		@NotNull final Player player,
		@NotNull final Location location
	) {
		player.teleportAsync(location, PlayerTeleportEvent.TeleportCause.PLUGIN);
	}

	public static void teleportTeam(
		@NotNull final UhcTeam team,
		@NotNull final Location location
	) {
		for (final var uhcPlayer : team.members()) {
			final var player = uhcPlayer.player();
			if (player == null) {
				continue;
			}
			teleportPlayer(player, location);
		}
	}

}
