package io.github.carlosdiamon.espectraluhc.espectraluhc.util;

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitWorld;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.block.BlockType;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public final class WorldEditUtil {

	public static Clipboard getClipBoard(
		@NotNull final File file,
		@NotNull final Logger logger
	) {
		if (!file.exists()) {
			logger.error("The schematic file {} does not exist", file.getName());
			return null;
		}

		final var format = ClipboardFormats.findByFile(file);

		if (format == null) {
			logger.error("The schematic file {} is not a valid schematic", file.getName());
			return null;
		}

		try (final var reader = format.getReader(new FileInputStream(file))) {
			return reader.read();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public static Region pasteSchematic(
		@NotNull final Clipboard clipboard,
		@NotNull final org.bukkit.World world,
		final int posX,
		final int posY,
		final int posZ
	) {
		final var worldSq = getWorld(world);
		try (
			final var editSession = WorldEdit.getInstance()
				                        .newEditSession(worldSq)
		) {
			final var location = BlockVector3.at(posX, posY, posZ);
			final var clipboardHolder = new ClipboardHolder(clipboard);
			final var operation = clipboardHolder
				                      .createPaste(editSession)
				                      .to(location)
				                      .copyBiomes(false)
				                      .copyEntities(true)
				                      .ignoreAirBlocks(false)
				                      .build();

			Operations.complete(operation);
			return new CuboidRegion(worldSq, location, location.add(clipboard.getDimensions()));
		}
	}

	public static Region generateCuboid(
		@NotNull final org.bukkit.World world,
		final BlockType blockType,
		final int posX,
		final int posY,
		final int posZ
	) {
		final var ww = getWorld(world);

		try(final var editSession = WorldEdit.getInstance().newEditSession(ww)) {
			final var cuboid = new CuboidRegion(ww, BlockVector3.at(posX, posY, posZ), BlockVector3.at(posX + 20, posY + 10, posZ + 20));
			editSession.makeCuboidFaces(cuboid, blockType);
			return cuboid;
		}
	}

	public static World getWorld(@NotNull final org.bukkit.World world) {
		return new BukkitWorld(world);
	}

}

