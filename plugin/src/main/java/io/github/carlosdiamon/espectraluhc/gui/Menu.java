package io.github.carlosdiamon.espectraluhc.gui;

import dev.triumphteam.gui.guis.BaseGui;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Menu {

	default void create(@NotNull final Player player) {
		create(player, null);
	}

	void create(
		@NotNull final Player player,
		@Nullable final BaseGui previousMenu
	);

}
