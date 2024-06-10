package io.github.carlosdiamon.espectraluhc.player;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.player.blacklist.BlackListedManager;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import team.unnamed.inject.Inject;

public class PlayerService {

	@Inject private MessageHandler messageHandler;
	@Inject private BlackListedManager blackListedManager;
	@Inject private Uhc uhc;

	public void addBlackListPlayer(
		@NonNull final Player player,
		@NonNull final OfflinePlayer target
	) {

		if (player.getUniqueId().equals(target.getUniqueId())) {
			messageHandler.send(player, "command.error.no-self", DecorationType.ERROR);
			return;
		}

		final var name = target.getName();

		if (name == null) { // impossible
			messageHandler.send(player, "player.error.not-found", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(name);

		if (blackListedManager.contains(name)) {
			messageHandler.send(player, "player.error.already-blacklisted", DecorationType.ERROR, resolver);
			return;
		}

		blackListedManager.addPlayer(target);
		messageHandler.send(player, "player.blacklist", DecorationType.SUCCESS, resolver);
	}

	public void removeBlackListPlayer(
		@NonNull final Player player,
		@NonNull final OfflinePlayer target
	) {
		if (player.getUniqueId().equals(target.getUniqueId())) {
			messageHandler.send(player, "command.error.no-self", DecorationType.ERROR);
			return;
		}

		final var name = target.getName();

		if (name == null) { // impossible
			messageHandler.send(player, "player.error.not-found", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(name);

		if (!blackListedManager.contains(name)) {
			messageHandler.send(player, "player.error.not-blacklisted", DecorationType.ERROR, resolver);
			return;
	}

		blackListedManager.removePlayer(target.getName());
		messageHandler.send(player, "player.unblacklist", DecorationType.SUCCESS, resolver);
	}

	public void playerRide(
		@NonNull final UhcPlayer uhcPlayer,
		@NonNull final Player player,
		final boolean ride
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		if (!PermissionHelper.hasPermission(player, "player.passenger")) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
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

		if (!PermissionHelper.hasPermission(player, "player.fly")) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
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

		if (!PermissionHelper.hasPermission(player, "player.glow")) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		player.setGlowing(glow);
		messageHandler.send(player, "player.glow", DecorationType.SUCCESS, ComponentArgument.resolveObject(glow));
	}
}