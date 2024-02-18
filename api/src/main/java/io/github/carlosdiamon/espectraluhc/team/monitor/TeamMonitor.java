package io.github.carlosdiamon.espectraluhc.team.monitor;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface TeamMonitor {

	void addPlayer(
		@NotNull final UhcPlayer target,
		@NotNull final Player playerTarget,
		@NotNull final UhcTeam team
	);

	void promotePlayer(
		@NotNull final UhcPlayer reference,
		@NotNull final Player playerReference,
		@NotNull final UhcPlayer target,
		@NotNull final Player playerTarget,
		@NotNull final UhcTeam team
	);

	void leavePlayer(
		@NotNull final UhcPlayer reference,
		@NotNull final Player playerReference,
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
