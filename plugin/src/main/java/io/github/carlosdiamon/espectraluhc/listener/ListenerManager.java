package io.github.carlosdiamon.espectraluhc.listener;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class ListenerManager {

	@Inject private Plugin plugin;

	public void load(final @NotNull Listener listener) {
		Bukkit.getPluginManager().registerEvents(listener, plugin);
	}

	public void load(final @NotNull Iterable<Listener> listeners) {
		listeners.forEach(this::load);
	}

	public void unload(final @NotNull Listener listener) {
		HandlerList.unregisterAll(listener);
	}

}
