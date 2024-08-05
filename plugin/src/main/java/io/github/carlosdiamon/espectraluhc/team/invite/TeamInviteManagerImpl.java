package io.github.carlosdiamon.espectraluhc.team.invite;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class TeamInviteManagerImpl implements TeamInviteManager {

	private final Map<UUID, TeamInviteService> inviteServices;
	private final Executor executor;
	@Inject private Logger logger;


	public TeamInviteManagerImpl() {
		this.inviteServices = new ConcurrentHashMap<>();
		this.executor = Executors.newCachedThreadPool();
	}

	@Override
	public @Nullable TeamInviteService get(@NotNull final UUID idTeam) {
		return inviteServices.get(idTeam);
	}

	@Override
	public void register(@NotNull final UUID idTeam) {
		if (inviteServices.containsKey(idTeam)) {
			logger.warn("[TeamInviteManager] TeamInviteService already registered {teamId = {}}", idTeam);
			return;
		}

		final var service = new TeamInviteServiceImpl(idTeam, executor);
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
