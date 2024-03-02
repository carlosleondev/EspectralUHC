package io.github.carlosdiamon.command;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.gui.menu.user.UserMenu;
import io.github.carlosdiamon.player.PlayerService;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.OptArg;
import me.fixeddev.commandflow.annotated.annotation.Suggestions;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;


public class PlayerCommand
	implements CommandClass {

	@Inject private UserMenu userMenu;
	@Inject private PlayerService playerService;

	@Command(names = "user", permission = "espectral.player.menu")
	public void donorMenu(@Sender final Player player) {
		userMenu.create(player);
	}

	@Command(names = { "chat", "tc" })
	public void playerChat(
		@Sender final UhcPlayer uhcPlayer,
		@Sender final Player player,
		@Suggestions(suggestions = {"global", "team"}) @OptArg final String channel
	) {
		playerService.changeChannel(uhcPlayer, player, channel);
	}

	@Command(names = "fly", permission = "espectral.player.fly")
	public void playerFly(final Player player) {
		playerService.playerFly(player, !player.isFlying());
	}

	@Command(names = "glow", permission = "espectral.player.glow")
	public void playerGlow(final Player player) {
		playerService.playerGlow(player, !player.isGlowing());
	}

	@Command(names = "ride", permission = "espectral.player.rider")
	public void playerRide(
		@Sender final UhcPlayer uhcPlayer,
		@Sender final Player player,
		@OptArg final String target
	) {
		playerService.playerRide(uhcPlayer, player, !uhcPlayer.isRide());
	}


}
