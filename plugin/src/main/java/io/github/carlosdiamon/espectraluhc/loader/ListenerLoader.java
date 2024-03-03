package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loader.Loader;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.listener.UhcListener;
import io.github.carlosdiamon.espectraluhc.listener.ListenerManager;
import io.github.carlosdiamon.espectraluhc.lobby.listener.LobbyListener;
import org.bukkit.event.Listener;
import team.unnamed.inject.Inject;

import java.util.Set;

public class ListenerLoader implements Loader {

	@Inject private Set<Listener> listeners;
	@Inject private ListenerManager listenerManager;

	@Inject private LobbyListener lobbyListener;
	@Inject private UhcListener uhcListener;
	@Inject private Uhc uhc;

	@Override
	public void load() {
		if (uhc.stage() != Stage.LOBBY) { // si se realizo backup
			listenerManager.load(uhcListener);
		} else  {
			listenerManager.load(lobbyListener);
		}

		listenerManager.load(listeners);
	}

	@Override
	public void unload() {
		listenerManager.unload(lobbyListener);
		listenerManager.unload(uhcListener);
	}
}
