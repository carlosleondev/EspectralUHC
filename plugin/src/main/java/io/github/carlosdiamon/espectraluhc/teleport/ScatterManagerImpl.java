package io.github.carlosdiamon.espectraluhc.teleport;

import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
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
			       .thenApply(location -> {
							 player.teleportAsync(location);
							 return player;
			       })
			       .exceptionally(ex -> {
							 logger.error("[ScatterManager] Error while scattering player.");
							 return null;
			       });
	}

	@Override
	public @NotNull CompletableFuture<Collection<Player>> scatterPlayer(
		final @NotNull Collection<Player> players,
		final @NotNull World world,
		final @NotNull LocationService service,
		final int radius
	) {
		return service.randomLocations(world,)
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
					       logger.error("[ScatterManager] Error while scattering team.",
										throwable);
					       return Collections.emptyList();
				       }

				       logger.info(
					       "[ScatterManager] Team {} has been scattered to {}.",
					       team.name(),
					       location);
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
			       .thenApply(locations -> {
				       final var list = new ArrayList<Player>();
				       final var iterator = locations.iterator();
				       teams.forEach(team -> {
					       final var loc = (iterator.hasNext()) ? iterator.next() : null;
					       if (loc != null) {
						       list.addAll(teleportTeam(team, loc));
					       }
				       });
				       return (Collection<Player>) list;
			       })
			       .exceptionally(ex -> {
				       logger.error("[ScatterManager] Error while scattering teams.", ex);
				       return null;
			       });
	}

	private @NotNull Collection<Player> teleportTeam(
		@NotNull final UhcTeam team,
		@NotNull final Location location
	) {
		final var list = new ArrayList<Player>(team.members()
			                                       .size());
		for (final var memberId : team.members()) {
			final var player = Bukkit.getPlayer(memberId);
			if (player == null) {
				continue;
			}
			player.teleportAsync(location);
			list.add(player);
		}
		return list;
	}
}
