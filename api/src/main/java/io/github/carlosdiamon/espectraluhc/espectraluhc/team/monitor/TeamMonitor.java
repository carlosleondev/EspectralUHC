package io.github.carlosdiamon.espectraluhc.espectraluhc.team.monitor;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface TeamMonitor {

	void addPlayer(
		@NotNull final UhcPlayer player,
		@NotNull final Player uhcPlayer,
		@NotNull final UhcTeam team
	);

	void addPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcPlayer target,
		@NotNull final UhcTeam team
	);

	void promotePlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcPlayer target,
		@NotNull final Player playerTarget,
		@NotNull final UhcTeam team
	);

	void renameTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team,
		@NotNull final String name
	);

	void recolorTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team,
		@NotNull final ColorHex color
	);

	void leavePlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	);

	void kickPlayerToTeam(
		@NotNull final UhcPlayer reference,
		@NotNull final Player playerReference,
		@NotNull final UhcPlayer target,
		@NotNull final Player playerTarget,
		@NotNull final UhcTeam team
	);

}
