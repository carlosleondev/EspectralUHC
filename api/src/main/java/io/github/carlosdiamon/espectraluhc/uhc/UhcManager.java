package io.github.carlosdiamon.espectraluhc.uhc;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface UhcManager {

	void uhcStart(@NotNull final Player player);

	void uhcStop(@NotNull final Player player);

	void idTask(final int idTask);

	int idTask();

}
