package io.github.carlosdiamon.espectraluhc.uhc;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface UhcManager {

	void startGame(@NotNull final Player reference);

	void stopGame(@NotNull final Player reference);

}
