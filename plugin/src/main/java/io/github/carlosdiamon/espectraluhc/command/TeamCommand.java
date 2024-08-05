package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.TeamService;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteHandle;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.team.monitor.TeamMonitor;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import org.bukkit.entity.Player;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.annotation.Command;
import team.unnamed.commandflow.annotated.annotation.OptArg;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.inject.Inject;

@Command(names = { "team", "t" })
public class TeamCommand
	implements CommandClass {

	@Inject private TeamInviteHandle inviteHandle;
	@Inject private TeamMonitor monitor;
	@Inject private TeamManager manager;
	@Inject private TeamService teamService;
	@Inject private MessageHandler messageHandler;
	@Inject private TeamConfigurationData teamConfigurationData;

	@Command(names = "create", desc = "create a team, you can specify the color.")
	public void createTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final String name,
		@OptArg final ColorHex color
	) {
		manager.createTeam(uhcSender, player, name, color);
	}

	@Command(names = "rename", desc = "rename a team.")
	public void renameTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender final UhcTeam team,
		final String name
	) {
		monitor.renameTeam(uhcSender, player, team, name);
	}

	@Command(names = "recolor", permission = "espectral.team.color", desc = "recolor a team.")
	public void colorTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender final UhcTeam team,
		final ColorHex color
	) {
		monitor.recolorTeam(uhcSender, player, team, color);
	}

	@Command(names = "reicon", permission = "espectral.team.icon", desc = "icon a team.")
	public void iconTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender final UhcTeam team,
		final String icon
	) {
		monitor.iconTeam(uhcSender, player, team, icon);
	}

	@Command(names = "promote", desc = "promote a player to captain.")
	public void promoteTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender final UhcTeam team,
		final UhcPlayer target
	) {
		final var targetPlayer = target.player();
		if (targetPlayer == null) {
			return;
		}
		monitor.promotePlayer(uhcSender, player, target, targetPlayer, team);
	}

	@Command(names = "disband", desc = "disband a team.")
	public void deleteTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		@Sender final UhcTeam team
	) {
		manager.disbandTeam(uhcSender, player, team);
	}

	@Command(names = "invite", desc = "invite a player to your team.")
	public void inviteTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender @OptArg UhcTeam team,
		final UhcPlayer target
	) {
		if (!teamConfigurationData.createTeam()) {
			messageHandler.send(player, "team.error.create-disabled", DecorationType.ERROR);
			return;
		}

		// Ordered by Coghlan.
		if (team == null) {
			team = manager.createDefaultTeam(uhcSender, player);
		}
		inviteHandle.invitePlayerToTeam(uhcSender, player, target, team);
	}

	@Command(names = "accept", desc = "accept a team invite.")
	public void inviteAccept(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final UhcTeam team
	) {
		inviteHandle.acceptInvite(uhcSender, player, team);
	}

	@Command(names = "deny", desc = "deny a team invite.")
	public void inviteDeny(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final UhcTeam team
	) {
		inviteHandle.denyInvite(uhcSender, player, team);
	}

	@Command(names = "leave", desc = "leave a team.")
	public void leaveTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		@Sender final UhcTeam team
	) {
		monitor.leavePlayer(uhcSender, player, team);
	}

	@Command(names = "kick", desc = "kick a player from your team.")
	public void kickTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		@Sender final UhcTeam team,
		final UhcPlayer target
	) {
		final var targetPlayer = target.player();
		if (targetPlayer == null) {
			return;
		}
		monitor.kickPlayerToTeam(uhcSender, player, target, targetPlayer, team);
	}

	@Command(names = "rigged", permission = "espectral.host", desc = "creates an empty team, no captain and no invitation service.")
	public void createEmptyTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final String name,
		final ColorHex color
	) {
		manager.createRiggedTeam(player, name, color);
	}

	@Command(names = "force-add", permission = "espectral.host", desc = "force add a player to a team.")
	public void forceAddTeam(
		final UhcTeam team,
		final UhcPlayer target
	) {
		final var player = target.player();
		if (player == null) {
			return;
		}
		monitor.addPlayer(target, player,  team);
	}

	@Command(names = "force-kick", permission = "espectral.host", desc = "force kick a player from a team.")
	public void forceRemoveTeam(
		@Sender final UhcPlayer reference,
		@Sender final Player referencePlayer,
		final UhcTeam team,
		final UhcPlayer target
	) {
		final var targetPlayer = target.player();
		if (targetPlayer == null) {
			return;
		}
		monitor.kickPlayerToTeam(reference, referencePlayer, target, targetPlayer, team);
	}
	@Command(names = "force-delete", permission = "espectral.host", desc = "force delete a team.")
	public void forceDeleteTeam(
		@Sender final UhcPlayer reference,
		@Sender final Player player,
		final UhcTeam team
	) {
		manager.disbandTeam(reference, player, team);
	}

	@Command(names = "delete-all", permission = "espectral.host", desc = "delete all teams.")
	public void deleteAllTeams(@Sender final Player player) {
		teamService.deleteAllTeams(player);
	}

	@Command(names = "red-vs-blue", permission = "espectral.host", desc = "create teams red vs blue.")
	public void redVsBlue(@Sender final Player player) {
		teamService.generateTeamRedVsBlue(player);
	}

	@Command(names = "random", permission = "espectral.host", desc = "create random teams.")
	public void random(@Sender final Player player) {
		teamService.generateTeamRandom(player);
	}

	@Command(names = "size", permission = "espectral.host", desc = "change the team size.")
	public void size(@Sender final Player player, final int size) {
		if (size < 1) {
			messageHandler.send(player, "team.error.size", DecorationType.ERROR);
			return;
		}
		teamConfigurationData.teamSize(size);
		messageHandler.send(player, "team.size", DecorationType.SUCCESS, ComponentArgument.resolveObject(size));
	}

	@Command(names = {"inv", "inventory", "backpack"}, desc = "open the team inventory.")
	public void teamInventory(
		@Sender final Player player,
		@Sender final UhcTeam team
	) {
		teamService.openInventory(player, team);
	}

}
