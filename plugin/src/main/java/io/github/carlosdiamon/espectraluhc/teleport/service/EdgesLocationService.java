package io.github.carlosdiamon.espectraluhc.teleport.service;

import io.github.carlosdiamon.espectraluhc.espectraluhc.util.RandomUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Singleton;

import java.util.concurrent.CompletableFuture;

@Singleton
public class EdgesLocationService
	extends AbstractLocationService {

	@Override
	public @NotNull CompletableFuture<Location> randomSafeLocation(
		final @NotNull World world,
		final int radius
	) {
		final var destiny = RandomUtil.randomBoolean();
		var x = 0;
		var z = 0;
		if (destiny) {
			x = RandomUtil.randomSign() * radius;
			z = RandomUtil.randomInt(-radius, radius);
		} else {
			x = RandomUtil.randomInt(-radius, radius);
			z = RandomUtil.randomSign() * radius;
		}
		return chunkLoad(
			world,
			x,
			z).thenCompose(location -> {
				       if (location == null) {
					       return randomSafeLocation(world, radius);
				       }
				       return CompletableFuture.completedFuture(location);
			});
	}

	@Override
	public String toString() {
		return "Edges Location.";
	}

}
