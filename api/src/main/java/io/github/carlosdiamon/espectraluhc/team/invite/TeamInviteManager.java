package io.github.carlosdiamon.espectraluhc.team.invite;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface TeamInviteManager {

	void register(
		@NotNull final UUID idTeam,
		@NotNull final TeamInviteService service
	);

	void remove(@NotNull final UUID idTeam);

	@Nullable TeamInviteService get(@NotNull final UUID idTeam);

}
