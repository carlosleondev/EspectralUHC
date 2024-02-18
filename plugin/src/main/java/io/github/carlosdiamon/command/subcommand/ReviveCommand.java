package io.github.carlosdiamon.command.subcommand;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.rezero.ReviveService;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;


@Command(names = "revive", permission = "uhc.host.revive", desc = "test")
public class ReviveCommand implements CommandClass {

	@Inject private ReviveService service;

	@Command(names = "", desc = "revive_action")
	public void revivePlayer(
		@Sender final Player sender,
		final UhcPlayer target
	) {
		service.revivePlayer(sender, target);
	}

	@Command(names = "delete")
	public void deletePlayer(
		@Sender final Player sender,
		final UhcPlayer target
	) {
		service.removePlayer(sender, target);
	}

}
