package io.github.carlosdiamon.espectraluhc.teleport;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import io.github.carlosdiamon.espectraluhc.espectraluhc.teleport.LocationService;
import io.github.carlosdiamon.espectraluhc.espectraluhc.teleport.ScatterManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.TeleportUtil;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ScatterManagerImpl
	implements ScatterManager {

	@Inject private Logger logger;

	@Override
	public @NotNull CompletableFuture<Player> scatterPlayer(
		final @NotNull Player player,
		final @NotNull World world,
		final @NotNull LocationService service,
		final int radius
	) {
		return service.randomSafeLocation(world, radius)
			       .handle((location, throwable) -> {
				       if (throwable != null) {
					       logger.error("[ScatterManager] Error while scattering player.", throwable);
					       return null;
				       }
				       TeleportUtil.teleportPlayer(player, location);
							 logger.info("[ScatterManager] {} has been scattered to {}.", player.getName(), location);
				       return player;
			       });
	}

	@Override
	public @NotNull CompletableFuture<Collection<Player>> scatterPlayer(
		final @NotNull Collection<Player> players,
		final @NotNull World world,
		final @NotNull LocationService service,
		final int radius
	) {
		return service.randomLocations(world, radius, players.size())
			       .handle((locations, throwable) -> {
				       if (throwable != null) {
					       logger.error("[ScatterManager] Error while scattering players.", throwable);
					       return Collections.emptyList();
				       }
				       final var iterator = locations.iterator();
				       players.forEach(player -> {
					       final var loc = (iterator.hasNext()) ?
					                       iterator.next() :
					                       null;
					       if (loc != null) {
						       TeleportUtil.teleportPlayer(player, loc);
									 logger.info("[ScatterManager] {} has been scattered to {}.", player.getName(), loc);
					       }
				       });

				       return players;
			       });
	}

	@Override
	public @NotNull CompletableFuture<Collection<Player>> scatterTeam(
		final @NotNull UhcTeam team,
		final @NotNull World world,
		final @NotNull LocationService service,
		final int radius
	) {
		return service.randomSafeLocation(world, radius)
			       .handle(((location, throwable) -> {
				       if (throwable != null) {
					       logger.error("[ScatterManager] Error while scattering team.", throwable);
					       return Collections.emptyList();
				       }
							 logger.info("[ScatterManager] Team {} has been scattered to {}.", team.name(), location);
				       return teleportTeam(team, location);
			       }));
	}

	@Override
	public @NotNull CompletableFuture<Collection<Player>> scatterTeam(
		final @NotNull Collection<UhcTeam> teams,
		final @NotNull World world,
		final @NotNull LocationService service,
		final int radius
	) {
		return service.randomLocations(world, radius, teams.size())
			       .handle((locations, throwable) -> {
				       if (throwable != null) {
					       logger.error("[ScatterManager] Error while scattering teams.", throwable);
					       return Collections.emptyList();
				       }
							 final var list = new ArrayList<Player>();
				       final var iterator = locations.iterator();
				       teams.forEach(team -> {
					       final var loc = (iterator.hasNext()) ?
					                       iterator.next() :
					                       null;
					       if (loc != null) {
						       list.addAll(teleportTeam(team, loc));
					       }
				       });
				       return list;
			       });
	}

	private List<Player> teleportTeam(UhcTeam team, Location location) {
		final var players = new ArrayList<Player>(team.members().size());
		for (final var uhcPlayer : team.members()) {
			final var player = uhcPlayer.player();
			if (player == null) {
				continue;
			}
			TeleportUtil.teleportPlayer(player, location);
			players.add(player);
		}
		return players;
	}

}
