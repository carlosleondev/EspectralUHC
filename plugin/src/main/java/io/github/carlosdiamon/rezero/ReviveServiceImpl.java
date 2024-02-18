package io.github.carlosdiamon.rezero;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.rezero.DeathPlayerData;
import io.github.carlosdiamon.espectraluhc.rezero.ReviveService;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.teleport.ScatterManager;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.teleport.service.ScatterLocationService;
import io.github.carlosdiamon.world.UhcWorld;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class ReviveServiceImpl
	implements ReviveService {

	@Inject private MessageHandler messageHandler;
	@Inject private ScatterManager scatterManager;
	@Inject private ScatterLocationService service;
	@Inject private Uhc uhc;
	@Inject private UhcWorld uhcWorld;
	@Inject private Logger logger;
	@Inject private UhcTeamStorage teamStorage;
	private final Cache<UUID, DeathPlayerData> cache;

	public ReviveServiceImpl() {
		this.cache = Caffeine.newBuilder()
			             .expireAfterWrite(15, TimeUnit.MINUTES)
			             .build();
	}

	@Override
	public void revivePlayer(final @NotNull Player player, final @NotNull UhcPlayer target) {
		final var resolver = ComponentArgument.resolveObject(target.username());
		if (uhc.stage() == Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		if (target.isLife()) {
			messageHandler.send(player, "player.error.alive", DecorationType.ERROR, resolver);
			return;
		}
		final var data = cache.getIfPresent(target.uniqueId());
		if (data == null) {
			messageHandler.send(player, "scatter.error.unknown", DecorationType.ERROR, resolver);
			return;
		}

		if (data.revive()) {
			target.life(true);
			final var team = teamStorage.getTeam(target.uniqueId());
			if (team != null) {
				team.life(true);
			}

			messageHandler.send(player, "scatter.revive.success", DecorationType.SUCCESS, resolver);
			messageHandler.send(Bukkit.getOnlinePlayers(), "scatter.revive.broadcast", DecorationType.INFO, resolver);
		} else {
			messageHandler.send(player, "player.error.offline", DecorationType.ERROR, resolver);
		}
	}

	@Override
	public void addPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Location location
	) {
		if (uhcPlayer.isLife()) {
			logger.error("[RevivePlayer] Player is alive");
			return;
		}

		final var player = uhcPlayer.player();

		if (player == null) {
			logger.error("[RevivePlayer] Player is null");
			return;
		}
		final var inventory = player.getInventory();
		final var data = new DeathPlayerData(
			uhcPlayer.uniqueId(),
			inventory.getArmorContents(),
			inventory.getArmorContents(),
			player.getLevel(),
			location
		);
		cache.put(uhcPlayer.uniqueId(), data);
		logger.info("[RevivePlayer] Player {} added to revive [5 minutes]", player.getName());
	}

	@Override
	public void removePlayer(final @NotNull Player player, final @NotNull UhcPlayer target) {
		final var data = cache.getIfPresent(target.uniqueId());
		final var resolver = ComponentArgument.resolveObject(target.username());
		if (data == null) {
			messageHandler.send(player, "scatter.error.unknown", DecorationType.ERROR, resolver);
			return;
		}
		cache.invalidate(target.uniqueId());
		messageHandler.send(player, "scatter.revive.remove", DecorationType.SUCCESS, resolver);
	}
}
