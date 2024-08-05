package io.github.carlosdiamon.espectraluhc.schematic;

import com.sk89q.worldedit.math.BlockVector3;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class BlockVector {

	private int blockX;
	private int blockY;
	private int blockZ;

	public BlockVector(
		int blockX,
		int blockY,
		int blockZ
	) {
		this.blockX = blockX;
		this.blockY = blockY;
		this.blockZ = blockZ;
	}

	public @NotNull BlockVector3 toVector3() {
		return BlockVector3.at(blockX, blockY, blockZ);
	}

	public @NotNull Location toLocation(@NotNull final World world) {
		return new Location(world, blockX, blockY, blockZ);
	}

	public static @NotNull BlockVector from(@NotNull final Location location) {
		return new BlockVector(location.getBlockX(), location.getBlockY(), location.getBlockZ());
	}

	public @NotNull BlockVector at(int blocks) {
		return at(blocks, blocks, blocks);
	}

	public @NotNull BlockVector at(@NotNull final BlockVector3 vector) {
		return at(vector.getBlockX(), vector.getBlockY(), vector.getBlockZ());
	}

	public @NotNull BlockVector at(@NotNull final BlockVector vector) {
		return at(vector.blockX(), vector.blockY(), vector.blockZ());
	}

	public @NotNull BlockVector divide(final int num) {
		return new BlockVector(
			this.blockX / num,
			this.blockY / num,
			this.blockZ / num
		);
	}

	public @NotNull BlockVector at(
		final int blockX,
		final int blockY,
		final int blockZ
	) {
		return new BlockVector(this.blockX + blockX, this.blockY + blockY, this.blockZ + blockZ);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;
		if (!(o instanceof final BlockVector that))
			return false;
		return blockX == that.blockX() && blockY == that.blockY() && blockZ == that.blockZ();
	}

	@Override
	public int hashCode() {
		return Objects.hash(blockX, blockY, blockZ);
	}

	@Override
	public String toString() {
		return "VectorBlock{" +
		       "blockX=" + blockX +
		       ", blockY=" + blockY +
		       ", blockZ=" + blockZ +
		       '}';
	}

	public int blockX() {
		return blockX;
	}

	public void blockX(final int blockX) {
		this.blockX = blockX;
	}

	public int blockY() {
		return blockY;
	}

	public void blockY(final int blockY) {
		this.blockY = blockY;
	}

	public int blockZ() {
		return blockZ;
	}

	public void blockZ(final int blockZ) {
		this.blockZ = blockZ;
	}
}
