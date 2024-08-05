package io.github.carlosdiamon.espectraluhc.command.subcommand;

import io.github.carlosdiamon.espectraluhc.world.WorldService;
import org.bukkit.entity.Player;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.annotation.Command;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.inject.Inject;

@Command(names = "lobby", permission = "espectral.host.lobby", desc = "Manipulates the game lobby.")
public class LobbyCommand implements CommandClass {
	@Inject private WorldService worldService;

	@Command(names = "build", desc = "Place the lobby in the center of the world, in addition to making a tp to all players present.")
	public void build(@Sender final Player player) {
		worldService.build(player);
	}

	@Command(names = "destroy", desc = "Destroys the lobby.")
	public void destroy(@Sender final Player player) {
		worldService.destroy(player);
	}

}
