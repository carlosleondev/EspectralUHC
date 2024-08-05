package io.github.carlosdiamon.espectraluhc.chapter;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public interface ChapterManager {

	void addChapter(@NotNull final Chapter chapter);

	void removeChapter(final int chapterId);

	@Nullable Chapter chapter(final int chapterId);

	@NotNull Chapter chapterOrCreate(final int chapterId);

	@NotNull Collection<Chapter> allChapters();

}
