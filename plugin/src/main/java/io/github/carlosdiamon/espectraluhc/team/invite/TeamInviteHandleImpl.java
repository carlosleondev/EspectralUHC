package io.github.carlosdiamon.espectraluhc.team.invite;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite.TeamInviteHandle;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite.TeamInviteManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.TeamHelper;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite.TeamInviteData;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.monitor.TeamMonitor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.ComponentUtil;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.UUID;

public class TeamInviteHandleImpl implements TeamInviteHandle {

	@Inject private TeamInviteManager manager;
	@Inject private MessageHandler messageHandler;
	@Inject private TeamMonitor monitorService;
	@Inject private TeamConfigurationData setting;
	@Inject private TeamHelper teamHelper;
	@Inject private Logger logger;
	@Inject private Uhc uhc;


	@Override
	public void invitePlayerToTeam(
		@NotNull final UhcPlayer reference,
		@NotNull final Player playerReference,
		@NotNull final UhcPlayer invited,
		@Nullable final UhcTeam team
	) {
		if (team == null) { // yes
			messageHandler.send(playerReference, "team.error.no-team", DecorationType.ERROR);
			return;
		}

		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(playerReference, "game.error.game-active", DecorationType.ERROR);
			return;
		}
		final var teamSize = setting.teamSize();

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(team.name(), playerReference.name()),
			Placeholder.styling("team_color", team.colorKyori()),
			Placeholder.component("max_size", ComponentUtil.parserObject(teamSize)),
			ComponentArgument.resolve(team)
		);

		if (reference.equals(invited)) {
			messageHandler.send(playerReference, "command.error.no-self", DecorationType.ERROR, resolver);
			return;
		}

		if (invited.hasTeam()) {
			messageHandler.send(playerReference, "team.error.already", DecorationType.ERROR,
			                    resolver
			);
			return;
		}

		if (team.members().size() >= teamSize) {
			messageHandler.send(playerReference, "team.error.full", DecorationType.ERROR, resolver);
			return;
		}

		if (!teamHelper.checkOwner(reference, team)) {
			messageHandler.send(playerReference, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		final var service = manager.get(team.uniqueId());

		if (service == null) {
			messageHandler.send(playerReference, "team.error.no-invite-service", DecorationType.INFO);
			return;
		}

		service.addInvite(new TeamInviteData(reference.uniqueId(), invited.uniqueId(), team));

		final var playerInvited = invited.player();

		if (playerInvited == null) {
			logger.error("[TeamInviteHandle] Player {} not found", invited.uniqueId());
			return;
		}


		messageHandler.send(playerReference, "team.invite.sent", DecorationType.INFO, resolver);
		messageHandler.send(playerInvited, "team.invite.received", DecorationType.INFO, resolver);
	}
	@Override
	public void acceptInvite(
		@NotNull final UhcPlayer invited,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		final var invite = getInvite(invited.uniqueId(), team);
		final var teamSize = setting.teamSize();

		final var tagTeam = TagResolver.resolver(
			ComponentArgument.resolveObject(team.name(), player.name()),
			ComponentArgument.resolve(team),
			Placeholder.component("max_size", ComponentUtil.parserObject(teamSize)),
			Placeholder.styling("team_color", team.colorKyori())
		);

		if (invite == null) {
			messageHandler.send(player, "team.invite.unknown", DecorationType.ERROR, tagTeam);
			return;
		}

		if (invited.hasTeam()) {
			messageHandler.send(player, "team.error.already", DecorationType.ERROR, tagTeam);
			return;
		}

		if (team.members().size() >= teamSize) {
			messageHandler.send(player, "team.error.full", DecorationType.ERROR, tagTeam);
			return;
		}

		messageHandler.send(player, "team.invite.accepted", DecorationType.INFO, tagTeam);
		monitorService.addPlayer(invited, player, team);
	}

	@Override
	public void denyInvite(
		@NotNull final UhcPlayer invited,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		final var service = manager.get(team.uniqueId());

		final var tagTeam = TagResolver.resolver(
			ComponentArgument.resolveObject(team.name()),
			ComponentArgument.resolve(team),
			Placeholder.styling("team_color", team.colorKyori())
		);

		if (service == null) {
			return;
		}

		if (service.getInvite(invited.uniqueId()) == null) {
			messageHandler.send(player, "team.invite.unknown", DecorationType.ERROR, tagTeam);
			return;
		}

		service.removeInvite(invited.uniqueId());
		messageHandler.send(player, "team.invite.declined", DecorationType.INFO, tagTeam);
	}

	private @Nullable TeamInviteData getInvite(
		@NotNull final UUID uniqueId,
		@NotNull final UhcTeam team
	) {
		final var service = manager.get(team.uniqueId());

		if (service == null) {
			return null;
		}

		return service.getInvite(uniqueId);
	}

}
