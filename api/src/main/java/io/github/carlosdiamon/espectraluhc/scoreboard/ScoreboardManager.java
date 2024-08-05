package io.github.carlosdiamon.espectraluhc.scoreboard;

import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardTemplate;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;

public interface ScoreboardManager {

	void assignBoard(
		@NotNull final Player player,
		@NotNull final String templateId
	);

	void disableBoard(@NotNull final Player player);

	void registerTemplate(@NotNull final BoardTemplate template);

	@Nullable BoardTemplate template(@NotNull final String id);

	void clear();

}

