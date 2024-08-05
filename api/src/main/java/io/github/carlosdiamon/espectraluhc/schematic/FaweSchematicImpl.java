package io.github.carlosdiamon.espectraluhc.schematic;

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitWorld;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.io.BuiltInClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.block.BlockType;
import org.bukkit.Material;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FaweSchematicImpl implements SchematicHandler {

	private final Path path;
	private final Logger logger;

	public FaweSchematicImpl(
		final Path path,
		final Logger logger
	) {
		this.path = path;
		this.logger = logger;
	}

	@Override
	public @Nullable Region pasteSchematic(
		@NotNull final String schematic,
		@NotNull final World world,
		@NotNull final BlockVector vector
	) {
		final var file = resolveFile(schematic, false);

		if (file == null) {
			logger.info("[FaweSchematic] The file \"{}\" does not exist.", schematic);
			return null;
		}

		final var bukkitWorld = new BukkitWorld(world);

		final var format = ClipboardFormats.findByFile(file);

		if (format == null) {
			logger.error("[FaweSchematic] No schematic found for the following file \"{}\".", schematic);
			return null;
		}

		try(final var session = WorldEdit.getInstance().newEditSession(bukkitWorld)) {
			try(final var reader = format.getReader(new FileInputStream(file))) {
				final var clip = reader.read();
				final var operation = new ClipboardHolder(clip)
					                      .createPaste(session)
					                      .to(vector.toVector3())
					                      .ignoreAirBlocks(false)
					                      .copyEntities(false)
					                      .build();
				Operations.complete(operation);
				return new Region(world, vector, vector.at(clip.getMaximumPoint()));
			} catch (final IOException | WorldEditException ex) {
				logger.error("[FaweSchematic] The schematic could not be pasted.", ex);
			}
		}

		return null;
	}

	@Override
	public void generateCuboid(
		@NotNull final Material material,
		@NotNull final Region region,
		final boolean face
	) {
		final var type = BlockType.REGISTRY.get(material.key().value());
		final var bukkitWorld = region.getBukkitWorld();

		try(final var session = WorldEdit.getInstance().newEditSession(bukkitWorld)) {
			final var cuboid = new CuboidRegion(
				bukkitWorld,
				region.minPoint().toVector3(),
				region.maxPoint().toVector3()
			);

			if (face) {
				session.makeCuboidFaces(cuboid, type);
			} else {
				session.setBlocks((com.sk89q.worldedit.regions.Region) cuboid, type);
			}

			session.flushQueue();
		} catch (final WorldEditException ex) {
			logger.error("[FaweSchematic] It was not possible to generate the cuboid.", ex);
		}
	}

	@Override
	public void saveSchematic(
		@NotNull final String schematic,
		@NotNull final Region region
	) {
		final var file = resolveFile(schematic, true);

		if (file == null) {
			logger.error("[FaweSchematic] The file \"{}\" does not exist.", schematic);
			return;
		}

		final var bukkitWorld = region.getBukkitWorld();
		final var cuboid = region.getCuboidRegion();
		final var clip = new BlockArrayClipboard(cuboid);

		try (final var session = WorldEdit.getInstance().newEditSession(bukkitWorld)) {
			final var copy = new ForwardExtentCopy(session, cuboid, clip, region.minPoint().toVector3());
			copy.setCopyingEntities(true);
			copy.setRemovingEntities(true);

			try {
				Operations.complete(copy);
			} catch (final WorldEditException ex) {
				logger.error("[FaweSchematic] The region could not be copied.");
			}

			try (final var writer = BuiltInClipboardFormat.FAST.getWriter(new FileOutputStream(file))) {
				writer.write(clip);
			} catch (final IOException ex) {
				logger.error("[FaweSchematic] An error occurred when saving the schematic in \"{}\".", schematic, ex);
			}
		}
	}

	private @Nullable File resolveFile(
		@NotNull final String schematic,
		final boolean create
	) {
		try {
			if (!Files.exists(path)) {
				Files.createDirectory(path);
			}

			final var schem = path.resolve((!schematic.endsWith(".schem")) ? schematic + ".schem" : schematic);

			if (Files.exists(schem)) {
				return schem.toFile();
			}

			if (create) {
				return Files.createFile(schem)
					       .toFile();
			}

		} catch (final IOException ex) {
			logger.error("[FaweSchematic] The schematic could not be obtained \"{}\".", schematic, ex);
		}

		return null;
	}


}
