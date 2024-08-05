package io.github.carlosdiamon.espectraluhc.schematic;

import com.sk89q.worldedit.bukkit.BukkitWorld;
import com.sk89q.worldedit.regions.CuboidRegion;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public record Region(
	@NotNull World world,
	@NotNull BlockVector minPoint,
	@NotNull BlockVector maxPoint
) {

	public @NotNull BlockVector getCenter() {
		return minPoint.at(maxPoint).divide(2);
	}

	public @NotNull BukkitWorld getBukkitWorld() {
		return new BukkitWorld(world);
	}

	public @NotNull CuboidRegion getCuboidRegion() {
		return new CuboidRegion(
			getBukkitWorld(),
			minPoint.toVector3(),
			maxPoint.toVector3()
		);
	}

	@Override
	public String toString() {
		return "Region{" +
		       "world=" + world.getName() +
		       ", minPoint=" + minPoint +
		       ", maxPoint=" + maxPoint +
		       '}';
	}
}
