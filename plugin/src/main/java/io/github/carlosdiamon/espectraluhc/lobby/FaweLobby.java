package io.github.carlosdiamon.espectraluhc.lobby;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.schematic.BlockVector;
import io.github.carlosdiamon.espectraluhc.schematic.Region;
import io.github.carlosdiamon.espectraluhc.schematic.SchematicHandler;
import io.github.carlosdiamon.espectraluhc.world.config.WorldConfig;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.concurrent.atomic.AtomicReference;

@Singleton
public class FaweLobby {

	@Inject private ConfigHandler<WorldConfig> configHandler;
	@Inject private SchematicHandler schematicHandler;
	@Inject private PluginExecutor pluginExecutor;

	// sus
	private final AtomicReference<Region> region = new AtomicReference<>();
	private final AtomicReference<Location> spawn = new AtomicReference<>();

	public void generate(@NotNull final World world) {
		final var config = configHandler.get().lobby();
		final var vector = new BlockVector(
			0,
			world.getSpawnLocation().getBlockY() + config.upperBlocks(),
			0
		);

		pluginExecutor.runAsync(() -> {
			var region = schematicHandler.pasteSchematic(config.schematic(), world, vector);

			if (region == null) {
				region = new Region(world, vector, vector.at(25, 12, 25));
				schematicHandler.generateCuboid(Material.BARRIER, region, true);
				final var center = region.getCenter();
				center.blockY(vector.blockY() + 2);
			}

			final var location = region.getCenter().toLocation(world);

			this.region.set(region);
			this.spawn.set(location);
			Bukkit.getOnlinePlayers().forEach(player -> player.teleportAsync(location));
		});
	}

	public void destroy() {
		if (region.get() == null) {
			return;
		}

		pluginExecutor.runAsync(() -> {
			schematicHandler.generateCuboid(Material.AIR, region.get(), false);
			this.region.set(null);
			this.spawn.set(null);
		});
	}

	public @Nullable Location getSpawn() {
		return this.spawn.get();
	}

}
