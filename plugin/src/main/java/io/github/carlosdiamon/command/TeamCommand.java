package io.github.carlosdiamon.command;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.team.monitor.TeamMonitor;
import io.github.carlosdiamon.team.invite.TeamInviteHandle;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = { "team", "t" })
public class TeamCommand
	implements CommandClass {

	private final TeamInventoryHandler inventoryHandle;
	private final TeamInviteHandle inviteHandle;
	private final MessageHandler messageHandler;
	private final TeamMonitor monitor;
	private final TeamManager manager;


	@Inject
	public TeamCommand(
		final TeamInventoryHandler inventoryHandle,
		final TeamInviteHandle inviteHandle,
		final MessageHandler messageHandler,
		final TeamMonitor monitor,
		final TeamManager manager
	) {
		this.inventoryHandle = inventoryHandle;
		this.inviteHandle = inviteHandle;
		this.messageHandler = messageHandler;
		this.monitor = monitor;
		this.manager = manager;
	}

	@Command(names = "create")
	public void createTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final String name
	) {
		manager.createTeam(uhcSender, player, name);
	}

	@Command(names = "disband")
	public void deleteTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		@Sender final UhcTeam team
	) {
		manager.deleteTeam(uhcSender, player, team);
	}

	@Command(names = "invite")
	public void inviteTeam(
		@Sender final UhcPlayer uhcSender,
		@Sender final Player player,
		@Sender final UhcTeam team,
		final UhcPlayer target
	) {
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
		final UhcPlayer target,
		final Player playerTarget
	) {
		monitor.kickPlayerToTeam(uhcSender, player, target, playerTarget, team);
	}

	@Command(names = "create-empty", permission = "uhc.team.force")
	public void createEmptyTeam(
		@Sender final Player player,
		@Sender final UhcPlayer uhcSender,
		final String name
	) {
		final var team = manager.createEmptyTeam(name, true);

		if (team == null) {
			messageHandler.send(player, "team.error.already-exists", DecorationType.ERROR);
			return;
		}

		messageHandler.send(
			player,
			"team.create",
			DecorationType.SUCCESS,
			ComponentArgument.resolve(team));
	}

	@Command(names = "force-add", permission = "uhc.team.force")
	public void forceAddTeam(
		final UhcTeam team,
		final Player targetPlayer,
		final UhcPlayer target
	) {
		monitor.addPlayer(target, targetPlayer,  team);
	}

	@Command(names = "force-kick", permission = "uhc.team.force")
	public void forceRemoveTeam(
		@Sender final UhcPlayer reference,
		@Sender final Player referencePlayer,
		final UhcTeam team,
		final UhcPlayer target,
		final Player targetPlayer
	) {
		monitor.kickPlayerToTeam(reference, referencePlayer, target, targetPlayer, team);
	}
	@Command(names = "force-delete", permission = "uhc.team.force")
	public void forceDeleteTeam(
		@Sender final Player player,
		final UhcTeam team
	) {
		messageHandler.send(
			player,
			"team.delete",
			DecorationType.SUCCESS,
			ComponentArgument.resolve(team));
		manager.forceDeleteTeam(team);
	}

	@Command(names = {"inv", "inventory", "backpack"})
	public void teamInventory(
		@Sender final Player player,
		@Sender final UhcTeam team
	) {
		inventoryHandle.openInventory(player, team);
	}

}
