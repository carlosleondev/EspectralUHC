package io.github.carlosdiamon.espectraluhc.inject.submodules;

import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandlerImpl;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import team.unnamed.inject.AbstractModule;
import team.unnamed.inject.Named;
import team.unnamed.inject.Provides;
import team.unnamed.inject.Singleton;

public class MessageModule extends AbstractModule {

	@Provides
	@Singleton
	@Named("menu")
	public MessageHandler menuHandler(
		final Formatter formatter,
		@Named("file_menu") final FileConfig config,
		final PluginExecutor executor
	) {
		return new MessageHandlerImpl(formatter, config, executor);
	}

	@Provides
	@Singleton
	public MessageHandler langHandler(
		final Formatter formatter,
		final FileConfig config,
		final PluginExecutor executor
	) {
		return new MessageHandlerImpl(formatter, config, executor);
	}

}
