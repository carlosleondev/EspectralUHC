package io.github.carlosdiamon.espectraluhc.player.blacklist;

import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Singleton
public class BlackListedManager {

	private final Set<String> blackListedPlayers;
	@Inject private Logger logger;

	public BlackListedManager() {
		this.blackListedPlayers = new HashSet<>();
	}

	public void addPlayer(@NotNull final OfflinePlayer offlinePlayer) {
		final var name = offlinePlayer.getName();

		if (name == null) {
			logger.error("[BlackListedManager] Error while adding player to blacklist. Player name is null.");
			return;
		}

		blackListedPlayers.add(name);
	}

	public void addPlayer(@NotNull final String name) {
		blackListedPlayers.add(name);
	}

	public void removePlayer(@Nullable final String name) {

		if (name == null) {
			logger.error("[BlackListedManager] Error while removing player from blacklist. Player name is null.");
			return;
		}

		blackListedPlayers.remove(name);
	}

	public boolean contains(@Nullable final String name) {
		if (name == null) {
			return false;
		}

		return blackListedPlayers.contains(name);
	}

	public @NotNull Set<String> blackListedPlayers() {
		return blackListedPlayers;
	}

}
