package io.github.carlosdiamon.espectraluhc.player;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;

public interface UhcPlayerStorage {

	void savePlayer(@NotNull final UhcPlayer player);

	void removePlayer(@NotNull final UhcPlayer player);

	void removePlayer(@NotNull final UUID uuid);

	void removeAll();

	@Nullable UhcPlayer getPlayer(@NotNull final UUID uuid);

	@NotNull Collection<UhcPlayer> players();

	@NotNull Collection<UhcPlayer> playersWithoutTeam();

	@NotNull Collection<UhcPlayer> alivePlayers();

}