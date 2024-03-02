package io.github.carlosdiamon.command;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteHandle;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.team.monitor.TeamMonitor;
import io.github.carlosdiamon.uhc.data.TeamConfigurationData;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.OptArg;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = { "team", "t" })
public class TeamCommand
	implements CommandClass {

	@Inject private TeamInventoryHandler inventoryHandle;
	@Inject private TeamInviteHandle inviteHandle;
	@Inject private TeamMonitor monitor;
	@Inject private TeamManager manager;

	@Inject private MessageHandler messageHandler;
	@Inject private TeamConfigurationData teamConfigurationData;

	@Command(names = "create")
	public void createTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final String name,
		@OptArg final ColorHex color
	) {
		manager.createTeam(uhcSender, player, name, color);
	}

	@Command(names = "rename")
	public void renameTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender final UhcTeam team,
		final String name
	) {
		monitor.renameTeam(uhcSender, player, team, name);
	}

	@Command(names = "recolor", permission = "espectral.team.color")
	public void colorTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender final UhcTeam team,
		final ColorHex color
	) {
		monitor.recolorTeam(uhcSender, player, team, color);
	}

	@Command(names = "disband")
	public void deleteTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		@Sender final UhcTeam team
	) {
		manager.disbandTeam(uhcSender, player, team);
	}

	@Command(names = "invite")
	public void inviteTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender @OptArg UhcTeam team,
		final UhcPlayer target
	) {
		// Ordered by Coghlan.
		if (!teamConfigurationData.createTeam()) {
			messageHandler.send(player, "team.error.create-disabled", DecorationType.ERROR);
			return;
		}

		if (team == null) {
			team = manager.createDefaultTeam(uhcSender, player);
		}
		inviteHandle.invitePlayerToTeam(uhcSender, player, target, team);
	}

	@Command(names = "accept")
	public void inviteAccept(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final UhcTeam team
	) {
		inviteHandle.acceptInvite(uhcSender, player, team);
	}

	@Command(names = "deny")
	public void inviteDeny(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final UhcTeam team
	) {
		inviteHandle.denyInvite(uhcSender, player, team);
	}

	@Command(names = "leave")
	public void leaveTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		@Sender final UhcTeam team
	) {
		monitor.leavePlayer(uhcSender, player, team);
	}

	@Command(names = "kick")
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

	@Command(names = "rigged", permission = "espectral.host")
	public void createEmptyTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final String name,
		final ColorHex color
	) {
		manager.createRiggedTeam(player, name, color);
	}

	@Command(names = "force-add", permission = "espectral.host")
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

	@Command(names = "force-kick", permission = "espectral.host")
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
	@Command(names = "force-delete", permission = "espectral.host")
	public void forceDeleteTeam(
		@Sender final UhcPlayer reference,
		@Sender final Player player,
		final UhcTeam team
	) {
		manager.disbandTeam(reference, player, team);
	}

	@Command(names = {"inv", "inventory", "backpack"})
	public void teamInventory(
		@Sender final Player player,
		@Sender final UhcPlayer uhcPlayer,
		@Sender final UhcTeam team
	) {
		inventoryHandle.openInventory(uhcPlayer, player, team);
	}

}
