package io.github.carlosdiamon.espectraluhc.player;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class UhcPlayerStorageImpl implements UhcPlayerStorage {

	private final Map<UUID, UhcPlayer> players;
	@Inject private Logger logger;

	public UhcPlayerStorageImpl() {
		this.players = new ConcurrentHashMap<>();
	}

	@Override
	public void savePlayer(final @NotNull UhcPlayer player) {
		players.put(player.uniqueId(), player);
		logger.info("[UhcPlayerStorage] Player saved: {id={}}", player.uniqueId());
	}

	@Override
	public void removePlayer(final @NotNull UhcPlayer player) {
		removePlayer(player.uniqueId());
	}

	@Override
	public void removePlayer(final @NotNull UUID uuid) {
		players.remove(uuid);
		logger.info("[UhcPlayerStorage] Player removed: {id={}}", uuid);
	}

	@Override
	public void removeAll() {
		logger.info("[UhcPlayerStorage] {} players removed", players.size());
		players.clear();
	}

	@Override
	public @Nullable UhcPlayer getPlayer(final @NotNull UUID uuid) {
		return players.get(uuid);
	}

	@Override
	public @NotNull Collection<UhcPlayer> players() {
		return Collections.unmodifiableCollection(players.values());
	}

	@Override
	public @NotNull Collection<UhcPlayer> playersWithoutTeam() {
		return players.values().stream()
			       .filter(uhcPlayer -> !uhcPlayer.hasTeam())
			       .toList();
	}

	@Override
	public @NotNull Collection<UhcPlayer> alivePlayers() {
		return players.values()
			       .stream()
			       .filter(UhcPlayer::isLife)
			       .collect(Collectors.toUnmodifiableSet());
	}

}
