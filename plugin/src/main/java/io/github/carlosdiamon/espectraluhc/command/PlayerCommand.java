package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.gui.menu.user.UserMenu;
import io.github.carlosdiamon.espectraluhc.player.PlayerService;
import org.bukkit.entity.Player;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.annotation.Command;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.inject.Inject;


public class PlayerCommand
	implements CommandClass {

	@Inject private UserMenu userMenu;
	@Inject private PlayerService playerService;

	@Command(names = "user", permission = "espectral.player.menu", desc = "Open the user menu")
	public void donorMenu(@Sender final Player player) {
		userMenu.openInventory(player);
	}

	@Command(names = "fly", permission = "espectral.player.fly", desc = "Enable or disable the fly mode")
	public void playerFly(final @Sender Player player) {
		playerService.playerFly(player, !player.isFlying());
	}

	@Command(names = "glow", permission = "espectral.player.glow", desc = "Enable or disable the glow mode")
	public void playerGlow(final @Sender Player player) {
		playerService.playerGlow(player, !player.isGlowing());
	}

	@Command(names = "ride", permission = "espectral.player.passenger", desc = "Enable or disable the ride mode")
	public void playerRide(
		@Sender final UhcPlayer uhcPlayer,
		@Sender final Player player
	) {
		playerService.playerRide(uhcPlayer, player, !uhcPlayer.isRide());
	}

}
