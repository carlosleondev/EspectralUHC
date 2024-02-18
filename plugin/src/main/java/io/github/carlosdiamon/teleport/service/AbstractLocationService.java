package io.github.carlosdiamon.teleport.service;

import ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor;
import io.github.carlosdiamon.espectraluhc.teleport.LocationService;
import io.papermc.paper.chunk.system.ChunkSystem;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_20_R3.CraftWorld;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public abstract class AbstractLocationService implements LocationService {

	private final Set<Material> BANNED_BLOCKS = Set.of(
		Material.CACTUS,
		Material.LAVA,
		Material.WATER,
		Material.POWDER_SNOW,
		Material.MAGMA_BLOCK
	);

	@Inject protected Logger logger;

	@Override
	public @NotNull CompletableFuture<List<Location>> randomLocations(
		final @NotNull World world,
		final int radius,
		final int amount
	) {
		final var futures = new CompletableFuture<?>[amount];
		for (int i = 0; i < amount; i++) {
			futures[i] = randomSafeLocation(world, radius);
		}

		return CompletableFuture.allOf(futures)
			       .thenApply(ignored -> Arrays.stream(futures)
				                             .map(future -> (Location) future.join())
				                             .toList());

	}

	protected @NotNull CompletableFuture<Location> chunkLoad(
		final World world,
		final int x,
		final int z
	) {
		final var xChunk = x >> 4;
		final var zChunk = z >> 4;
		final var serverLevel =((CraftWorld) world).getHandle();
		final var loadedChunk = serverLevel.chunkSource.getChunkAtIfLoadedImmediately(xChunk, zChunk);

		if (loadedChunk != null) {
			final var y = findSafeY(world, loadedChunk, xChunk, zChunk);
			if (y == -1) {
				return CompletableFuture.completedFuture(null);
			}
			return CompletableFuture.completedFuture(new Location(world, x, y, z));
		}

		final var future = new CompletableFuture<Location>();
		ChunkSystem.scheduleChunkLoad(
			serverLevel,
			xChunk,
			zChunk,
			true,
			ChunkStatus.FULL,
			true,
			PrioritisedExecutor.Priority.HIGH,
			chunkAccess -> {
				final var y = findSafeY(world, chunkAccess, xChunk, zChunk);

				if (y == -1) {
					future.complete(null);
					return;
				}
				future.complete(new Location(world, x, y, z));
			});
		return future;
	}

	protected double findSafeY(
		@NotNull final World world,
		@NotNull final ChunkAccess chunk,
		final int x,
		final int z
	) {
		final var xInChunk = x & 15;
		final var zInChunk = z & 15;

		final var min = world.getMinHeight() - 2;

		for (int y = world.getMaxHeight() - 1; y >= min; y--) {
			final var material = chunk.getBlockState(xInChunk, y, zInChunk).getBukkitMaterial();
			if (BANNED_BLOCKS.contains(material) || material.isAir()) {
				continue;
			}
			final var blockAbove = chunk.getBlockState(xInChunk, y + 1, zInChunk);
			final var blockAboveSquared = chunk.getBlockState(xInChunk, y + 2, zInChunk);
			if (blockAbove.isAir() && blockAboveSquared.isAir()) {
				logger.info("Found safe location at [x={}, y={}, z={}]", x, y, z);
				return y + 0.5;
			} else {
				return -1;
			}
		}
		return -1;
	}

}
