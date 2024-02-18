package io.github.carlosdiamon.team.invite;

import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteManager;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeamInviteManagerImpl implements TeamInviteManager {

	private final Map<UUID, TeamInviteService> inviteServices;
	private final Logger logger;

	@Inject
	public TeamInviteManagerImpl(final Logger logger) {
		this.inviteServices = new HashMap<>();
		this.logger = logger;
	}

	@Override
	public void register(
		@NotNull final UUID idTeam,
		@NotNull final TeamInviteService service
	) {
		if (inviteServices.containsKey(idTeam)) {
			logger.warn("[TeamInviteManager] TeamInviteService already registered {teamId = {}}", idTeam);
			return;
		}

		inviteServices.put(idTeam, service);
		logger.info("[TeamInviteManager] TeamInviteService registered {teamId = {}}", idTeam);
	}

	@Override
	public @Nullable TeamInviteService get(@NotNull final UUID idTeam) {
		return inviteServices.get(idTeam);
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
