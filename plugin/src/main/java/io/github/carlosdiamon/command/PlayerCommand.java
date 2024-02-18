package io.github.carlosdiamon.command;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.gui.menu.donator.DonorMenu;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.OptArg;
import me.fixeddev.commandflow.annotated.annotation.Suggestions;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;


public class PlayerCommand
	implements CommandClass {

	@Inject private MessageHandler messageHandler;
	@Inject private DonorMenu donorMenu;
	@Inject private Uhc uhc;


	@Command(names = "vip", permission = "uhc.vip")
	public void donorMenu(@Sender final Player player) {
		donorMenu.create(player);
	}

	@Command(names = { "chat", "tc" })
	public void playerChat(
		@Sender final UhcPlayer uhcplayer,
		@Sender final Player player,
		@Suggestions(suggestions = {"global", "team"}) @OptArg final String channel
	) {
		if (!uhcplayer.hasTeam()) {
			messageHandler.send(player, "team.error.no-team", DecorationType.ERROR);
			return;
		}

		if (channel != null) {
			switch (channel.toLowerCase()) {
				case "global" -> uhcplayer.teamChat(false);
				case "team" -> uhcplayer.teamChat(true);
				default -> {
					messageHandler.send(
						player,
						"player.error.channel-unknown",
						DecorationType.ERROR,
						ComponentArgument.resolveObject(channel)
					);
					return;
				}
			}
		} else {
			uhcplayer.teamChat(!uhcplayer.isTeamChat());
		}

		messageHandler.send(
			player,
			"player.chat",
			DecorationType.INFO,
			ComponentArgument.resolveObject(uhcplayer.isTeamChat() ? "Team" : "Global"));
	}

	@Command(names = "fly", permission = "uhc.lobby.fly")
	public void playerFly(final Player player) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}
		player.setAllowFlight(!player.getAllowFlight());
		messageHandler.send(player, "vip.fly", DecorationType.INFO, ComponentArgument.resolveObject(player.getAllowFlight()));
	}

}
