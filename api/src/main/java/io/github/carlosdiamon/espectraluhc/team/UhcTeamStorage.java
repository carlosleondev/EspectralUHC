package io.github.carlosdiamon.espectraluhc.team;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class UhcTeamStorage {

	private Map<UUID, UhcTeam> teams;

	public UhcTeamStorage() {
		this.teams = new ConcurrentHashMap<>();
	}

	public @Nullable UhcTeam getTeam(final @Nullable UUID id) {
		if (id == null) {
			return null;
		}

		return teams.get(id);
	}

	public @Nullable UhcTeam getTeam(final @NotNull String name) {
		return teams.values().stream()
			.filter(team -> team.name().equalsIgnoreCase(name))
			.findFirst()
			.orElse(null);
	}

	public @NotNull Collection<UhcTeam> allTeams() {
		return Collections.unmodifiableCollection(teams.values());
	}

	public void saveTeam(final @NotNull UhcTeam team) {
		teams.put(team.uniqueId(), team);
	}


	public void deleteTeam(final @NotNull UhcTeam team) {
		teams.remove(team.uniqueId());
	}

	public void teams(final Map<UUID, UhcTeam> teams) {
		this.teams = teams;
	}

	public @NotNull Map<UUID, UhcTeam> allTeamsMap() {
		return teams;
	}

}
