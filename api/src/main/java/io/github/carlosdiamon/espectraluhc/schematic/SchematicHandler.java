package io.github.carlosdiamon.espectraluhc.schematic;

import org.bukkit.Material;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface SchematicHandler {

	@Nullable Region pasteSchematic(
		@NotNull final String schematic,
		@NotNull final World world,
		@NotNull final BlockVector vector
	);

	void generateCuboid(
		@NotNull final Material material,
		@NotNull final Region region,
		final boolean face
	);

	void saveSchematic(
		@NotNull final String schematic,
		@NotNull final Region region
	);

}
