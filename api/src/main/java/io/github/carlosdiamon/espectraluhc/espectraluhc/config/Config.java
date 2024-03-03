package io.github.carlosdiamon.espectraluhc.espectraluhc.config;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.loader.ConfigurationLoader;

import java.util.concurrent.CompletableFuture;

public interface Config {

	String HEADER =
		"""
		[EspectralUHC]
		Author: CarlosDiamon | Version: v1.0
		Github: https://github.com/carlosdiamon/EspectralUHC
		MiniMessageViewer: https://webui.advntr.dev/
		Format: https://docs.advntr.dev/minimessage/format.html
		Material: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html
		Sound: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Sound.html
		""";

	@NotNull CompletableFuture<Boolean> reload();

	@NotNull ConfigurationLoader<? extends ConfigurationNode> loader();

}
