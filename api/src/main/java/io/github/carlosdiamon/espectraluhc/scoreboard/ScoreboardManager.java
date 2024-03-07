package io.github.carlosdiamon.espectraluhc.scoreboard;

import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardTemplate;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface ScoreboardManager {

	void assignBoard(
		@NonNull final Player player,
		@NonNull final String templateId
	);

	void disableBoard(@NonNull final Player player);

	void registerTemplate(@NonNull final BoardTemplate template);

	@Nullable BoardTemplate template(@NonNull final String id);

	void clear();

}

