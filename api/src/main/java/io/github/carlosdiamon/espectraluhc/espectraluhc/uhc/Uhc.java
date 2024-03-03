package io.github.carlosdiamon.espectraluhc.espectraluhc.uhc;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagMap;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagMapImpl;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.UUID;

public interface Uhc extends TagArgument, Serializable {
	@Override
	default @NotNull TagMap holders() {
		final var holders = new TagMapImpl("uhc", 9);
		holders.put("id", uhcGameId());
		holders.put("host", host());
		holders.put("current_chapter", currentChapter());
		holders.put("duration_chapter", durationChapter());
		holders.put("pvp_chapter", pvpChapter());
		holders.put("final_chapter", finalChapter());
		holders.put("alive_teams", aliveTeams());
		holders.put("task_id", taskId());
		holders.put("stage", stage());
		return holders;
	}
	@NotNull UUID uhcGameId();

	void uhcGameId(@NotNull final UUID uhcGameId);

	@NotNull String host();

	void host(@NotNull final String host);

	int currentChapter();

	void currentChapter(final int currentChapter);

	int currentChapterTime();

	void currentChapterTime(final int currentChapterTime);

	int pvpChapter();

	void pvpChapter(final int pvpChapter);

	int finalChapter();

	void finalChapter(final int finalChapter);

	int healthChapter();

	void healthChapter(final int healthChapter);

	int durationChapter();

	void durationChapter(final int durationChapter);

	void incrementCurrentChapterTime();

	int aliveTeams();

	void aliveTeams(final int aliveTeams);

	void incrementAliveTeams();

	void decrementAliveTeams();

	@NotNull Stage stage();

	int taskId();

	void taskId(final int taskId);

	void stage(@NotNull final Stage stage);

}
