package io.github.carlosdiamon.espectraluhc.team.invite;

import io.github.carlosdiamon.espectraluhc.team.UhcTeam;

import java.util.UUID;

public record TeamInviteData(
	UUID inviter,
	UUID invited,
	UhcTeam team
) {

}
