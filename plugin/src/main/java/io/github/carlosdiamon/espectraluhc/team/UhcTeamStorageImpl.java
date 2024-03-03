package io.github.carlosdiamon.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class UhcTeamStorageImpl implements UhcTeamStorage {

	private final Map<UUID, UhcTeam> teams;
	@Inject private Logger logger;

	public UhcTeamStorageImpl() {
		this.teams = new ConcurrentHashMap<>();
	}

	@Override
	public void saveTeam(final @NotNull UhcTeam team) {
		teams.put(team.uniqueId(), team);
		logger.info("[TeamStorage] save team {}.", team.name());
	}

	@Override
	public void removeTeam(final @NotNull UhcTeam team) {
		removeTeam(team.uniqueId());
	}

	@Override
	public void removeTeam(final @NotNull UUID teamId) {
		teams.remove(teamId);
		logger.info("[TeamStorage] remove team {id={}}.", teamId);
	}

	@Override
	public void removeAll() {
		logger.info("[TeamStorage] remove {} teams.", teams.size());
		teams.clear();
	}

	@Override
	public @Nullable UhcTeam getTeam(final @Nullable UUID teamId) {
		if (teamId == null) { // ¯\_(ツ)_/¯
			return null;
		}
		return teams.get(teamId);
	}

	@Override
	public @Nullable UhcTeam getTeam(final @NotNull String name) {
		return teams.values().stream()
			.filter(team -> team.name().equalsIgnoreCase(name))
			.findFirst()
			.orElse(null);
	}

	@Override
	public @NotNull Collection<UhcTeam> teams() {
		return Collections.unmodifiableCollection(teams.values());
	}

	@Override
	public @NotNull Collection<UhcTeam> aliveTeams() {
		return teams.values().stream()
			.filter(UhcTeam::isLife)
			.toList();
	}
}
