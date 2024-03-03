package io.github.carlosdiamon.espectraluhc.espectraluhc.world;

import org.bukkit.World;
import org.bukkit.WorldType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface WorldGenerator {

	@Nullable World create(
		@NotNull final String name,
		@NotNull final World.Environment environment,
		@NotNull final WorldType type,
		final long seed
	);

	@Nullable World create(@NotNull final String name);

	@Nullable World create(@NotNull final String name, final long seed);

	void delete(
		@Nullable final World world,
		final boolean save
	);

}
