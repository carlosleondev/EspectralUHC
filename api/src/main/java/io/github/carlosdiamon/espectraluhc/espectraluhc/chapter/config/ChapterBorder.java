package io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public record ChapterBorder(
	int chapterId,
	int size,
	int seconds
) {
}
