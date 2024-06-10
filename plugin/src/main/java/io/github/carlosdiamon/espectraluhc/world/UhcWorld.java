package io.github.carlosdiamon.espectraluhc.world;

import io.github.carlosdiamon.espectraluhc.util.PropertiesHandler;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class UhcWorld {

	@Inject private PropertiesHandler propertiesHandler;

	public String name() {
		return propertiesHandler.getProperty("level-name");
	}

	public World world() {
		return Bukkit.getWorld(name());
	}

	public @NotNull List<World> worlds() {
		return Bukkit.getWorlds()
			       .stream()
			       .filter(world -> world.getName().contains(name()))
			       .collect(Collectors.toList());
	}
}
