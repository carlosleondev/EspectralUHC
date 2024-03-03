package io.github.carlosdiamon.espectraluhc.lobby;

import com.sk89q.worldedit.MaxChangedBlocksException;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.world.block.BlockTypes;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.lobby.config.LobbyConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.WorldEditUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public class FaweLobby
	implements Lobby {

	@Inject private ConfigHandler<LobbyConfig> configHandler;
	@Inject private Logger logger;
	@Inject @Named("schematic") private Path path;
	private Location location;
	private Region region;

	@Override
	public @NotNull CompletableFuture<Location> build(@NotNull final World world) {
		final var fileName = configHandler.get().schematic();
		final var y = world.getSpawnLocation().getBlockY() + configHandler.get().upperBlocks();
		final var x = world.getSpawnLocation().getBlockX();
		final var z = world.getSpawnLocation().getBlockZ();

		if (!Files.isDirectory(path)) {
			logger.error("[Lobby] Schematic directory {} is not a directory.", path.getFileName());
			this.region = WorldEditUtil.generateCuboid(world, BlockTypes.BARRIER, x, y, z);
		} else if (fileName.isEmpty()) {
			logger.info("[Lobby] Schematic filename is empty, load cuboid.");
			this.region = WorldEditUtil.generateCuboid(world, BlockTypes.BARRIER, x, y, z);
		} else {
			final var file = path.resolve(fileName).toFile();

			final var clipboard = WorldEditUtil.getClipBoard(file, logger);

			if (clipboard == null) {
				logger.error("[Lobby] Failed to load schematic.");
				this.region = WorldEditUtil.generateCuboid(world, BlockTypes.BARRIER, x, y, z);
			} else {
				this.region = WorldEditUtil.pasteSchematic(clipboard, world, x, y, z);
				logger.info("[Lobby] Schematic loaded {}.", fileName);

				final var pasteLocation = new Location(world, x, y, z);
				final var center = clipboard.getRegion().getCenter();
				final var origin = clipboard.getOrigin();

				this.location = new Location(
					world,
					pasteLocation.getBlockX() + (center.getBlockX() - origin.getBlockX()),
					pasteLocation.getBlockY() + (center.getBlockY() - origin.getBlockY()),
					pasteLocation.getBlockZ() + (center.getBlockZ() - origin.getBlockZ())
				);
				return CompletableFuture.completedFuture(location);
			}
		}

		final var center = region.getCenter();
		this.location = new Location(
			world,
			center.getBlockX(),
			y + 2,
			center.getBlockZ()
		);

		return CompletableFuture.completedFuture(location);
	}

	@Override
	public void destroy(@NotNull final World world) {
		if (region == null) {
			logger.info("[Lobby] Region is null, load cuboid.");
			return;
		}

		final var worldSquared = WorldEditUtil.getWorld(world);

		try (
			final var ess = WorldEdit.getInstance()
				                .newEditSession(worldSquared)
		) {
			ess.setBlocks(region, BlockTypes.AIR);
			logger.info("[Lobby] Schematic removed.");
		} catch (MaxChangedBlocksException e) {
			logger.error("[Lobby] Error while removing schematic.", e);
		}
		this.location = null;
	}

	@Override
	public @Nullable Location spawnLocation() {
		return location;
	}
}
