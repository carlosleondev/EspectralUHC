package io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;

import java.util.UUID;

public record TeamInviteData(
	UUID inviter,
	UUID invited,
	UhcTeam team
) {

}
