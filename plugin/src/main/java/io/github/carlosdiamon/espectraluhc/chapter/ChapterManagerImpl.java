package io.github.carlosdiamon.espectraluhc.chapter;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class ChapterManagerImpl implements ChapterManager {

	private final Map<Integer, Chapter> chapters;
	@Inject private Logger logger;

	public ChapterManagerImpl() {
		this.chapters = new HashMap<>();
	}

	@Override
	public void addChapter(final @NotNull Chapter chapter) {
		if (chapters.containsKey(chapter.getId())) {
			logger.warn("[ChapterManager] Chapter with id {} already exists", chapter.getId());
			return;
		}

		chapters.put(chapter.getId(), chapter);
		logger.info("[ChapterManager] Chapter with id {} added", chapter.getId());
	}

	@Override
	public void removeChapter(final int chapterId) {
		if (!chapters.containsKey(chapterId)) {
			logger.warn("[ChapterManager] Chapter with id {} does not exist", chapterId);
			return;
		}

		chapters.remove(chapterId);
		logger.info("[ChapterManager] Chapter with id {} removed", chapterId);
	}

	@Override
	public @Nullable Chapter chapter(final int chapterId) {
		return chapters.get(chapterId);
	}

	@Override
	public @NotNull Chapter chapterOrCreate(final int chapterId) {
		return chapters.getOrDefault(chapterId, new Chapter(chapterId));
	}

	@Override
	public @NotNull Collection<Chapter> allChapters() {
		return chapters.values();
	}
}
