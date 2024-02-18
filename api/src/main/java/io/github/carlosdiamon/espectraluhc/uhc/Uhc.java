package io.github.carlosdiamon.espectraluhc.uhc;

import io.github.carlosdiamon.espectraluhc.component.argument.TagArgument;
import io.github.carlosdiamon.espectraluhc.component.argument.TagMap;
import io.github.carlosdiamon.espectraluhc.component.argument.TagMapImpl;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.UUID;

public interface Uhc extends TagArgument, Serializable {
	@Override
	default @NotNull TagMap holders() {
		final var holders = new TagMapImpl("uhc", 4);
		holders.put("id", uhcGameId());
		holders.put("host", host());
		holders.put("currentChapter", currentChapter());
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

	@NotNull Stage stage();

	void stage(@NotNull final Stage stage);

}
