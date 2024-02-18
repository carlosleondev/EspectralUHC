package io.github.carlosdiamon.espectraluhc.rezero;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface ReviveService {

	void revivePlayer(
		@NotNull final Player player,
		@NotNull final UhcPlayer target
	);

	void addPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Location location
	);

	void removePlayer(
		@NotNull final Player player,
		@NotNull final UhcPlayer target
	);


}
