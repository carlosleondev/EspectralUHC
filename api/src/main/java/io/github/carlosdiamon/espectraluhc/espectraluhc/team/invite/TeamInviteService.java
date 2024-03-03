package io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface TeamInviteService {

	void addInvite(@NotNull final TeamInviteData data);

	void removeInvite(@NotNull final UUID idPlayer);

	@Nullable TeamInviteData getInvite(@NotNull final UUID idPlayer);

	@NotNull UUID idTeam();
}
