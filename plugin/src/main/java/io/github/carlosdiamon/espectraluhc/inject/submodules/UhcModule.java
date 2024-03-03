package io.github.carlosdiamon.espectraluhc.inject.submodules;

import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcImpl;
import team.unnamed.inject.AbstractModule;
import team.unnamed.inject.Provides;
import team.unnamed.inject.Singleton;

public class UhcModule extends AbstractModule {

	@Provides
	@Singleton
	public Uhc gameInstance(final ConfigHandler<ChapterConfig> configHandler) {
		final var config = configHandler.get().module();

		return new UhcImpl(
			config.defaultDuration(),
			config.finalChapter(),
			config.defaultHealthChapter(),
			config.defaultPvPChapter()
		);
	}

}
