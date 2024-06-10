package io.github.carlosdiamon.espectraluhc.rezero;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ReviveService {

	void revivePlayer(
		@NotNull final Player player,
		@NotNull final UhcPlayer target,
		@Nullable final World world
	);

	void scatterPlayer(
		@NotNull final Player player,
		@NotNull final UhcPlayer uhcTarget,
		@NotNull final UhcTeam team
	);

	void addPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final DeathPlayerData data
	);

	void addPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final Location location
	);

	void removePlayer(
		@NotNull final Player player,
		@NotNull final UhcPlayer reference
	);

}
