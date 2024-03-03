package io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface TeamInviteHandle {

	void invitePlayerToTeam(
		@NotNull final UhcPlayer reference,
		@NotNull final Player playerReference,
		@NotNull final UhcPlayer invited,
		@Nullable final UhcTeam team
	);

	void acceptInvite(
		@NotNull final UhcPlayer invited,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	);

	void denyInvite(
		@NotNull final UhcPlayer invited,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	);

}
