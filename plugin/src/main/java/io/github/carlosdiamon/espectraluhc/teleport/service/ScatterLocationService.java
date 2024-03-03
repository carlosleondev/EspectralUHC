package io.github.carlosdiamon.espectraluhc.teleport.service;

import io.github.carlosdiamon.espectraluhc.espectraluhc.util.RandomUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Singleton;

import java.util.concurrent.CompletableFuture;

@Singleton
public class ScatterLocationService
	extends AbstractLocationService {


	@Override
	public @NotNull CompletableFuture<Location> randomSafeLocation(
		final @NotNull World world,
		final int radius
	) {
		return chunkLoad(
			world,
			RandomUtil.randomInt(-radius, radius),
			RandomUtil.randomInt(-radius, radius))
			       .thenCompose(location -> {
				       if (location == null) {
					       return randomSafeLocation(world, radius);
				       }
				       return CompletableFuture.completedFuture(location);
						 });
	}

	@Override
	public String toString() {
		return "Random Location";
	}

}
