package io.github.carlosdiamon.espectraluhc.teleport.service;

import ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor;
import io.github.carlosdiamon.espectraluhc.teleport.LocationService;
import io.papermc.paper.chunk.system.ChunkSystem;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_20_R3.CraftWorld;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public abstract class AbstractLocationService
	implements LocationService {

	private final Set<Material> BANNED_BLOCKS = Set.of(
		Material.CACTUS,
		Material.POWDER_SNOW,
		Material.MAGMA_BLOCK
	);

	private final Set<Material> LEAVES = Set.of(
		Material.OAK_LEAVES,
		Material.SPRUCE_LEAVES,
		Material.BIRCH_LEAVES,
		Material.JUNGLE_LEAVES,
		Material.ACACIA_LEAVES,
		Material.MANGROVE_LEAVES,
		Material.AZALEA_LEAVES,
		Material.CHERRY_LEAVES,
		Material.DARK_OAK_LEAVES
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
		final var serverLevel = ((CraftWorld) world).getHandle();
		final var loadedChunk = serverLevel.chunkSource.getChunkAtIfLoadedImmediately(xChunk, zChunk);

		if (loadedChunk != null) {
			final var y = findSafeY(world, loadedChunk, x, z);
			if (y == -1) {
				return CompletableFuture.completedFuture(null);
			}
			return CompletableFuture.completedFuture(new Location(world, x, y, z));
		}

		final var future = new CompletableFuture<Location>();
		ChunkSystem.scheduleChunkLoad(serverLevel, xChunk, zChunk, ChunkStatus.FULL, true,
		                              PrioritisedExecutor.Priority.NORMAL, chunk -> {
			final var y = findSafeY(world, chunk, x, z);
				if (y == -1) {
					future.complete(null);
					return;
				}
				future.complete(new Location(world, x, y, z));
		});
		return future;
	}

	private int findSafeY(
		@NotNull final World world,
		@NotNull final ChunkAccess chunk,
		final int x,
		final int z
	) {
		final var xChunk = x & 15;
		final var zChunk = z & 15;

		var y = world.getHighestBlockYAt(x, z);
		var block = chunk.getBlockState(xChunk, y, zChunk).getBukkitMaterial();

		while (LEAVES.contains(block) && y > world.getMinHeight()) {
			y--;
			block = chunk.getBlockState(xChunk, y, zChunk).getBukkitMaterial();
		}

		if (!BANNED_BLOCKS.contains(block) && block.isSolid()) {
			final var blockAbove = chunk.getBlockState(xChunk, y + 1, zChunk).getBukkitMaterial();
			final var blockAboveAbove = chunk.getBlockState(xChunk, y + 2, zChunk).getBukkitMaterial();
			if (blockAbove.isAir() && blockAboveAbove.isAir()) {
				logger.info("[LocationService] Found safe location. {x= {}, y={}, z= {}}", x, y + 1, z);
				return y + 1;
			}
		}
		return -1;
	}
}
