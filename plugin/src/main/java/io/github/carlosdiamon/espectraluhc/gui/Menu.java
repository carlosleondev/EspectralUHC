package io.github.carlosdiamon.espectraluhc.gui;

import dev.triumphteam.gui.guis.BaseGui;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Menu {

	void create(@NotNull final Player player);

	default void create(@NotNull final Player player, @Nullable final BaseGui previousMenu) {
		create(player);
	}

}
