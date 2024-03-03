package io.github.carlosdiamon.espectraluhc.world;

import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PropertiesHandler;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UhcWorld {

	@Inject private PropertiesHandler propertiesHandler;
	@Inject private ConfigHandler<UhcConfig> configHandler;


	public String name() {
		return propertiesHandler.getProperty("level-name");
	}

	public World world() {
		return Bukkit.getWorld(name());
	}

	public @NotNull Set<String> ignoreWorlds() {
		return configHandler.get().world()
			       .blackList();
	}


	public @NotNull List<World> worldsNotIgnored() {
		if (ignoreWorlds().isEmpty()) {
			return Bukkit.getWorlds();
		}

		return Bukkit.getWorlds()
			       .stream()
			       .filter(world -> !ignoreWorlds().contains(world.getName()))
			       .collect(Collectors.toList());
	}
}
