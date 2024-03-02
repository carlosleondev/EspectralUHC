package io.github.carlosdiamon.command;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.rezero.ReviveService;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.OptArg;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.World;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = "revive", permission = "espectral.host.revive")
public class ReviveCommand implements CommandClass {

	@Inject private ReviveService reviveService;
	@Command(names = "player")
	public void revive(
		@Sender final Player player,
		final UhcPlayer target,
		@OptArg World world
	) {
		reviveService.revivePlayer(player, target, world);
	}

	@Command(names = "scatter")
	public void reviveScatter(
		@Sender final Player player,
		final UhcPlayer target,
		final UhcTeam team
	) {
		reviveService.scatterPlayer(player, target, team);
	}

	@Command(names = "remove")
	public void delete(
		@Sender final Player player,
		final UhcPlayer target
	) {
		reviveService.removePlayer(player, target);
	}

}
