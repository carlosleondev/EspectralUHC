package io.github.carlosdiamon.espectraluhc.espectraluhc.scoreboard;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface ScoreBoard {
	void update();

	void addPlayer(@NotNull final Player player);
	void removePlayer(@NotNull final Player player);

	void close();

	@NotNull String id();

}
