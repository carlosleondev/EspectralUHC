package io.github.carlosdiamon.espectraluhc.espectraluhc.team;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;

public interface UhcTeamStorage {

	void saveTeam(@NotNull final UhcTeam team);

	void removeTeam(@NotNull final UhcTeam team);

	void removeTeam(@NotNull final UUID teamId);

	void removeAll();

	@Nullable UhcTeam getTeam(@Nullable final UUID teamId);

	@Nullable UhcTeam getTeam(@NotNull final String name);

	@NotNull Collection<UhcTeam> teams();

	@NotNull Collection<UhcTeam> aliveTeams();

}
