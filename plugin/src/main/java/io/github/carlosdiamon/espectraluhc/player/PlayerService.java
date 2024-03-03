package io.github.carlosdiamon.espectraluhc.player;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import team.unnamed.inject.Inject;

public class PlayerService {

	@Inject private MessageHandler messageHandler;
	@Inject private Uhc uhc;

	public void playerRide(
		@NonNull final UhcPlayer uhcPlayer,
		@NonNull final Player player,
		final boolean ride
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		uhcPlayer.ride(ride);
		messageHandler.send(player, "player.ride", DecorationType.SUCCESS, ComponentArgument.resolveObject(ride));
	}

	public void playerFly(
		@NonNull final Player player,
		final boolean fly
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		player.setAllowFlight(fly);
		messageHandler.send(player, "player.fly", DecorationType.SUCCESS, ComponentArgument.resolveObject(fly));
	}

	public void playerGlow(
		@NonNull final Player player,
		final boolean glow
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		player.setGlowing(glow);
		messageHandler.send(player, "player.glow", DecorationType.SUCCESS, ComponentArgument.resolveObject(glow));
	}

	public void changeChannel(
		@NonNull final UhcPlayer uhcPlayer,
		@NonNull final Player player,
		@Nullable final String channel
	) {
		if (!uhcPlayer.hasTeam()) {
			messageHandler.send(player, "team.error.no-team", DecorationType.ERROR);
			return;
		}

		if (channel != null) {
			switch (channel.toLowerCase()) {
				case "global" -> uhcPlayer.teamChat(false);
				case "team" -> uhcPlayer.teamChat(true);
				default -> {
					messageHandler.send(player, "player.error.channel-unknown", DecorationType.ERROR,
					                    ComponentArgument.resolveObject(channel)
					);
					return;
				}
			}
		} else {
			uhcPlayer.teamChat(!uhcPlayer.isTeamChat());
		}

		messageHandler.send(player, "player.chat", DecorationType.INFO,
		                    ComponentArgument.resolveObject(uhcPlayer.isTeamChat() ? "Team" : "Global")
		);
	}

}
