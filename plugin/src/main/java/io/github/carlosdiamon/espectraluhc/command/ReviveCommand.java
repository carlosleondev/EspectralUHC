package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.rezero.ReviveService;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.World;
import org.bukkit.entity.Player;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.annotation.Command;
import team.unnamed.commandflow.annotated.annotation.OptArg;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.inject.Inject;

@Command(names = "revive", permission = "espectral.host.revive")
public class ReviveCommand implements CommandClass {

	@Inject private ReviveService reviveService;
	@Command(names = {"", "player"}, desc = "revive a player using his data or by placing him directly on the map.")
	public void revive(
		@Sender final Player player,
		final UhcPlayer target,
		@OptArg World world
	) {
		reviveService.revivePlayer(player, target, world);
	}

	@Command(names = "scatter", desc = "place a player on the map with a pre-made team.")
	public void reviveScatter(
		@Sender final Player player,
		final UhcPlayer target,
		final UhcTeam team
	) {
		reviveService.scatterPlayer(player, target, team);
	}

	@Command(names = "remove", desc = "remove a player from the revive cache data.")
	public void delete(
		@Sender final Player player,
		final UhcPlayer target
	) {
		reviveService.removePlayer(player, target);
	}

}
