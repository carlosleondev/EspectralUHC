package io.github.carlosdiamon.espectraluhc.espectraluhc.teleport;

import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface LocationService {

	@NotNull CompletableFuture<Location> randomSafeLocation(
		@NotNull final World world,
		final int radius
	);

	@NotNull CompletableFuture<List<Location>> randomLocations(
		@NotNull final World world,
		final int radius,
		final int amount
	);

}
