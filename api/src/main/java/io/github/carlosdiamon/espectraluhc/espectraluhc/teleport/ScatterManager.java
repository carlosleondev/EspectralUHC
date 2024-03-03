package io.github.carlosdiamon.espectraluhc.espectraluhc.teleport;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public interface ScatterManager {

	@NotNull CompletableFuture<Player> scatterPlayer(
		@NotNull final Player player,
		@NotNull final World world,
		@NotNull final LocationService service,
		final int radius
	);

	@NotNull CompletableFuture<Collection<Player>> scatterPlayer(
		@NotNull final Collection<Player> players,
		@NotNull final World world,
		@NotNull final LocationService service,
		final int radius
	);

	@NotNull CompletableFuture<Collection<Player>> scatterTeam(
		@NotNull final UhcTeam team,
		@NotNull final World world,
		@NotNull final LocationService service,
		final int radius
	);

	@NotNull CompletableFuture<Collection<Player>> scatterTeam(
		@NotNull final Collection<UhcTeam> teams,
		@NotNull final World world,
		@NotNull final LocationService service,
		final int radius
	);

}
