package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = "chat", desc = "Change the chat channel.")
public class ChatCommand implements CommandClass {

	@Inject private MessageHandler messageHandler;
	@Command(names = "", desc = "Toggle the team chat channel.")
	public void toggleChannel(
		@Sender final Player player,
		@Sender final UhcPlayer uhcPlayer
	) {
		if ((uhcPlayer.isLife() || PermissionHelper.hasPermission(player, "chat.bypass") && uhcPlayer.hasTeam())) {
			final var channel = uhcPlayer.channel().equals("global") ? "team" : "global";
			uhcPlayer.channel(channel);
		}
		messageHandler.send(player, "channel.changed", DecorationType.SUCCESS, ComponentArgument.resolveObject(uhcPlayer.channel()));
	}

	@Command(names = {"global", "default"}, desc = "Change the chat channel to global.")
	public void globalChannel(
		@Sender final Player player,
		@Sender final UhcPlayer uhcPlayer
	) {
		if (!(uhcPlayer.isLife() && PermissionHelper.hasPermission(player, "chat.bypass"))) {
			messageHandler.send(player, "channel.error.global", DecorationType.ERROR);
			return;
		}

		uhcPlayer.channel("global");
		messageHandler.send(player, "channel.changed", DecorationType.SUCCESS, ComponentArgument.resolveObject(uhcPlayer.channel()));
	}

	@Command(names = "team", desc = "Change the chat channel to team.")
	public void teamChannel(
		@Sender final Player player,
		@Sender final UhcPlayer uhcPlayer
	) {
		if (!(uhcPlayer.isLife() && PermissionHelper.hasPermission(player, "chat.bypass"))) {
			messageHandler.send(player, "channel.error.no-permission", DecorationType.ERROR);
			return;
		}

		if (uhcPlayer.hasTeam()) {
			uhcPlayer.channel("team");
			messageHandler.send(player, "channel.changed", DecorationType.SUCCESS, ComponentArgument.resolveObject(uhcPlayer.channel()));
		} else {
			messageHandler.send(player, "team.error.no-team", DecorationType.ERROR);
		}
	}

	@Command(names = "staff", permission = "espectral.staff.chat", desc = "Change the chat channel to staff.")
	public void staffChannel(
		@Sender final Player player,
		@Sender final UhcPlayer uhcPlayer
	) {
		uhcPlayer.channel("staff");
		messageHandler.send(player, "channel.changed", DecorationType.SUCCESS, ComponentArgument.resolveObject(uhcPlayer.channel()));
	}

	@Command(names = "spectator", permission = "espectral.spectator.chat", desc = "Change the chat channel to spectator.")
	public void spectatorChannel(
		@Sender final Player player,
		@Sender final UhcPlayer uhcPlayer
	) {
		uhcPlayer.channel("spectator");
		messageHandler.send(player, "channel.changed", DecorationType.SUCCESS, ComponentArgument.resolveObject(uhcPlayer.channel()));
	}


}
