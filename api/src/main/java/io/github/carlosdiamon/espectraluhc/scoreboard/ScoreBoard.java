package io.github.carlosdiamon.espectraluhc.scoreboard;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface ScoreBoard {

	void title(@NotNull final Component component);

	void lines(@NotNull final List<Component> component);

	void viewer(@NotNull Player player);

	@NotNull Player viewer();

	void close();

	@NotNull String template();

}
