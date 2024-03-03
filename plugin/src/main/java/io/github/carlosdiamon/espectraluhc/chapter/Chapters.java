package io.github.carlosdiamon.espectraluhc.chapter;

import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config.ChapterBorder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class Chapters {


	private Map<Integer, Chapter> customChapters;
	private Map<Integer, ChapterBorder> border;

	public Chapters() {
		this.customChapters = new HashMap<>();
		this.border = new HashMap<>();
	}

	public void addChapter(@NotNull final Chapter chapter) {
		customChapters.put(chapter.chapterId(), chapter);
	}

	public @Nullable Chapter getChapter(final int chapterId) {
		return customChapters.get(chapterId);
	}

	public void removeChapter(final int chapterId) {
		customChapters.remove(chapterId);
	}

	public void removeBorder(final int chapterId) {
		border.remove(chapterId);
	}

	public void putBorder(final int chapterId, @NotNull final ChapterBorder chapterBorder) {
		if (chapterId < 1 || chapterId > customChapters.size()) {
			throw new IllegalArgumentException("[Chapters] Chapter id must be between 1 and " + customChapters.size());
		}
		border.put(chapterId, chapterBorder);
	}

	public @Nullable ChapterBorder getBorder(final int chapterId) {
		return border.get(chapterId);
	}

	public void customChapters(final Map<Integer, Chapter> customChapters) {
		this.customChapters = customChapters;
	}
	public Collection<Chapter> allChapters() {
		return customChapters.values();
	}
	public int chaptersCount() {
		return customChapters.size();
	}

	public void border(final Map<Integer, ChapterBorder> border) {
		this.border = border;
	}

	public Map<Integer, ChapterBorder> border() {
		return border;
	}
}
