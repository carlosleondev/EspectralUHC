package io.github.carlosdiamon.espectraluhc.espectraluhc.world;

import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface WorldManager {

	void createWorld(
		@NotNull final Player sender,
		final long seed
	);

	void seedWorld(
		@NotNull final Player sender,
		final long seed
	);

	void unloadWorld(
		@NotNull final Player sender,
		@NotNull final World world
	);

	@NotNull List<World> allWorlds();

}
