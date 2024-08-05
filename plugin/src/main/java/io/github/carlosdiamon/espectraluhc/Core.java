package io.github.carlosdiamon.espectraluhc;

import io.github.carlosdiamon.espectraluhc.loader.Loader;
import io.github.carlosdiamon.espectraluhc.expansion.EspectralPlaceHolderApi;
import io.github.carlosdiamon.espectraluhc.inject.MainModule;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.megavex.scoreboardlibrary.api.ScoreboardLibrary;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Injector;

import java.util.Set;

public class Core extends JavaPlugin {

	private final Injector injector;
	private final ComponentLogger componentLogger;

	@Inject private Set<Loader> loaders;
	@Inject private ScoreboardLibrary library;
	@Inject private EspectralPlaceHolderApi expansion;

	public Core() {
		injector = Injector.create(new MainModule(this));
		componentLogger = getComponentLogger();
	}

	@Override
	public void onEnable() {
		injector.injectMembers(this);
		expansion.register();
		componentLogger.info(component("<gradient:#b3e2ec:#3c59ea>Plugin active ~ | Author: <red><bold>CarlosDiamon"));

		loaders.forEach(Loader::load);

	}

	@Override
	public void onDisable() {
		componentLogger.info(component("<gradient:#ff0000:#800000>Plugin disable ~ Bye! "));
		loaders.forEach(Loader::unload);
		library.close();
	}

	private Component component(@NotNull final String message) {
		return MiniMessage.miniMessage()
			       .deserialize(message);
	}

}
