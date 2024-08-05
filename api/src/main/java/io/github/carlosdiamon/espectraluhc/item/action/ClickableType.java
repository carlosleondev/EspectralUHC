package io.github.carlosdiamon.espectraluhc.item.action;

import org.bukkit.event.block.Action;
import org.jetbrains.annotations.NotNull;

public enum ClickableType {
	RIGHT_CLICK,
	LEFT_CLICK;

	public static @NotNull ClickableType fromAction(@NotNull final Action action) {
		switch (action) {
			case RIGHT_CLICK_AIR, RIGHT_CLICK_BLOCK -> {
				return RIGHT_CLICK;
			}
			case LEFT_CLICK_AIR, LEFT_CLICK_BLOCK -> {
				return LEFT_CLICK;
			}
		}
		throw new IllegalArgumentException("[ClickableType] Unknown action: " + action);
	}
}
