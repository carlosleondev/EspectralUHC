package io.github.carlosdiamon.espectraluhc.rezero;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.monitor.TeamMonitor;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.teleport.service.ScatterLocationService;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class ReviveServiceImpl
	implements ReviveService {

	private static final int DURATION = 10;
	private final Cache<UUID, DeathPlayerData> cache;
	@Inject private ScatterLocationService scatterService;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private MessageHandler messageHandler;
	@Inject private TeamManager teamManager;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private TeamMonitor teamMonitor;
	@Inject private UhcWorld uhcWorld;
	@Inject private Logger logger;
	@Inject private Uhc uhc;

	public ReviveServiceImpl() {
		this.cache = Caffeine.newBuilder()
			             .expireAfterWrite(DURATION, TimeUnit.MINUTES)
			             .build();
	}

	@Override
	public void revivePlayer(
		final @NotNull Player player,
		final @NotNull UhcPlayer target,
		final @Nullable World world
	) {
		if (uhc.stage() == Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(target.username());

		if (target.isLife()) {
			messageHandler.send(player, "scatter.error.player-alive", DecorationType.ERROR, resolver);
			return;
		}

		final var reference = target.player();

		if (reference == null || !reference.isOnline()) {
			messageHandler.send(player, "player.error.offline", DecorationType.ERROR, resolver);
			return;
		}

		final var data = cache.getIfPresent(reference.getUniqueId());

		target.life(true);
		reference.setHealth(20);
		reference.setFoodLevel(20);

		pluginExecutor.run(() -> {
			if (data == null) {
				logger.info("[ReviveService] Data not found for player {}, scattering player on the map.", target.username());
				scatter(reference, (world == null) ? uhcWorld.world() : world);
			} else {
				logger.info("[ReviveService] Reviving player {}.", target.username());
				data.restore(reference);
				final var dataLocation = data.location();
				if (!isSafeLocation(dataLocation)) {
					scatter(reference, dataLocation.getWorld());
				} else {
					TeleportUtil.teleportPlayer(reference, dataLocation);
					reference.setGameMode(GameMode.SURVIVAL);
				}

				var team = teamStorage.getTeam(target.teamId());

				if (team == null) {
					teamManager.createDefaultTeam(target, reference); // Check if this is necessary ?
				} else {
					if (!team.isLife()) {
						team.life(true);
						uhc.incrementAliveTeams();
						logger.info("[ReviveService] Team {} revived.", team.name());
					}
				}

			}
			target.channel("global");
			messageHandler.send(player, "scatter.revive.success", DecorationType.SUCCESS, resolver);
			messageHandler.send(Bukkit.getOnlinePlayers(), "scatter.revive.broadcast", DecorationType.INFO, resolver);
		});
	}

	private void scatter(
		@NotNull final Player player,
		@Nullable final World world
	) {
		if (world == null) {
			logger.error("[ReviveService] World not found.");
			return;
		}

		scatterService.randomSafeLocation(world, (int) world.getWorldBorder().getSize() / 2)
			.whenComplete((location, throwable) -> {
				if (throwable != null) {
					logger.error("[ReviveService] Error while scattering player {}.", player.getName(), throwable);
					return;
				}

				TeleportUtil.teleportPlayer(player, location);
				player.setGameMode(GameMode.SURVIVAL);
			});
	}

	@Override
	public void scatterPlayer(
		final @NotNull Player player,
		final @NotNull UhcPlayer target,
		final @NotNull UhcTeam team
	) {
		if (uhc.stage() == Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(target.username()),
			ComponentArgument.resolve(team),
			Placeholder.styling("team_color", team.color().kyori())
		);

		if (target.isLife()) {
			messageHandler.send(player, "scatter.error.player-alive", DecorationType.ERROR, resolver);
			return;
		}

		if (!team.isLife()) {
			messageHandler.send(player, "scatter.error.no-team-alive", DecorationType.ERROR, resolver);
			return;
		}

		final var reference = target.player();

		if (reference == null || !reference.isOnline()) {
			messageHandler.send(player, "player.error.offline", DecorationType.ERROR, resolver);
			return;
		}

		if (!target.hasTeam()) {
			teamMonitor.addPlayer(target, player, team);
		} else if (!team.uniqueId().equals(target.teamId())) {
			messageHandler.send(player, "scatter.error.no-same-team", DecorationType.ERROR, resolver);
			return;
		}

		target.life(true);
		final var members = team.members()
			                    .stream()
			                    .map(Bukkit::getPlayer)
			                    .filter(Objects::nonNull)
			                    .filter(member -> !member.getGameMode().equals(GameMode.SPECTATOR))
			                    .toList();

		if (members.isEmpty()) {
			final var world = uhcWorld.world();
			if (world == null) {
				logger.error("[ReviveService] World not found, wtf?.");
				messageHandler.send(player, "game.error.world-not-found", DecorationType.ERROR);
				return;
			}
			scatter(reference, world);
		} else {
			TeleportUtil.teleportPlayer(reference, members.get(0).getLocation());
		}

		target.channel("global");
		messageHandler.send(player, "scatter.revive.success", DecorationType.SUCCESS, resolver);
		messageHandler.send(Bukkit.getOnlinePlayers(), "scatter.revive.broadcast", DecorationType.INFO, resolver);
	}

	private boolean isSafeLocation(@NotNull final Location location) {
		final var worldBorder = location.getWorld().getWorldBorder();
		if (worldBorder.isInside(location)) {
			final var block = location.getBlock().getRelative(0, 5, 0);
			return block.getType().isAir();
		}
		return false;
	}

	@Override
	public void addPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final DeathPlayerData data
	) {
		cache.put(uhcPlayer.uniqueId(), data);
		logger.info("Player {} added to revive cache.", uhcPlayer);
	}

	@Override
	public void addPlayer(
		final @NotNull UhcPlayer uhcPlayer,
		final @NotNull Player player,
		final @NotNull Location location
	) {
		final var data = new DeathPlayerData(
			uhcPlayer.teamId(),
			player.getInventory().getContents(),
			player.getInventory().getArmorContents(),
			player.getLevel(),
			location
		);

		addPlayer(uhcPlayer, data);
	}

	@Override
	public void removePlayer(final @NotNull Player player, final @NotNull UhcPlayer reference) {
		if (uhc.stage() == Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(reference.username());

		if (reference.isLife()) {
			messageHandler.send(player, "scatter.error.alive", DecorationType.ERROR, resolver);
			return;
		}

		final var data = cache.getIfPresent(player.getUniqueId());

		if (data == null) {
			messageHandler.send(player, "scatter.error.data-not-found", DecorationType.ERROR, resolver);
			return;
		}

		cache.invalidate(player.getUniqueId());
		messageHandler.send(player, "scatter.revive.remove", DecorationType.SUCCESS, resolver);
		logger.info("Player {} removed from revive cache.", player.getName());
	}
}
