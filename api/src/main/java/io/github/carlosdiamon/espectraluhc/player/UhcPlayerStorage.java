package io.github.carlosdiamon.espectraluhc.player;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class UhcPlayerStorage {

	private Map<UUID, UhcPlayer> players;

	public UhcPlayerStorage() {
		this.players = new ConcurrentHashMap<>();
	}

	public @Nullable UhcPlayer getPlayer(UUID uuid) {
		return players.get(uuid);
	}

	public @NotNull Collection<UhcPlayer> allPlayers() {
		return Collections.unmodifiableCollection(players.values());
	}

	public @NotNull Set<UhcPlayer> lifePlayers() {
		return players.values()
			                  .stream()
			                  .filter(UhcPlayer::isLife)
			                  .collect(Collectors.toUnmodifiableSet());
	}

	public void savePlayer(@NotNull final UhcPlayer player) {
		players.put(player.uniqueId(), player);
	}

	public void deletePlayer(@NotNull final UhcPlayer player) {
		players.remove(player.uniqueId());
	}

	public void deletePlayer(@NotNull final UUID uuid) {
		players.remove(uuid);
	}

	public void players(final Map<UUID, UhcPlayer> players) {
		this.players = players;
	}

	public Map<UUID, UhcPlayer> players() {
		return players;
	}
}