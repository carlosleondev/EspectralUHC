package io.github.carlosdiamon.espectraluhc.team.manager;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface TeamManager {

	void createTeam(
		@NotNull final UhcPlayer reference,
		@NotNull final Player player,
		@NotNull final String name
	);

	UhcTeam createEmptyTeam(
		@NotNull final String name,
		final boolean random
	);

	void deleteTeam(
		@NotNull final UhcPlayer reference,
		@NotNull final Player player,
		@Nullable final UhcTeam team
	);

	void forceDeleteTeam(@NotNull final UhcTeam team);

}
