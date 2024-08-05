package io.github.carlosdiamon.espectraluhc.item.action;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface ItemAction {

	void onClick(
		@NotNull final Player player,
		@NotNull final ClickableType type
	);

}
