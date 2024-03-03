package io.github.carlosdiamon.espectraluhc.team.invite;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite.TeamInviteManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite.TeamInviteService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;

public class TeamInviteManagerImpl implements TeamInviteManager {

	private final Map<UUID, TeamInviteService> inviteServices;
	@Inject private Executor executor;
	@Inject private Logger logger;


	public TeamInviteManagerImpl() {
		this.inviteServices = new HashMap<>();
	}

	@Override
	public @Nullable TeamInviteService get(@NotNull final UUID idTeam) {
		return inviteServices.get(idTeam);
	}

	@Override
	public void register(final @NotNull UUID idTeam) {
		final var service = new TeamInviteServiceImpl(idTeam, executor);
		if (inviteServices.containsKey(idTeam)) {
			logger.warn("[TeamInviteManager] TeamInviteService already registered {teamId = {}}", idTeam);
			return;
		}

		inviteServices.put(idTeam, service);
		logger.info("[TeamInviteManager] TeamInviteService registered {teamId = {}}", idTeam);
	}

	@Override
	public void remove(@NotNull final UUID idTeam) {
		if (!inviteServices.containsKey(idTeam)) {
			logger.warn("[TeamInviteManager] TeamInviteService not registered {teamId = {}}", idTeam);
			return;
		}

		inviteServices.remove(idTeam);
		logger.info("[TeamInviteManager] TeamInviteService removed {teamId = {}}", idTeam);
	}
}
