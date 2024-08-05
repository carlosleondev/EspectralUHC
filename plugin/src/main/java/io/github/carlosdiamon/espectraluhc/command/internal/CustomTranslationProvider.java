package io.github.carlosdiamon.espectraluhc.command.internal;

import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import team.unnamed.commandflow.Namespace;
import team.unnamed.commandflow.translator.TranslationProvider;
import team.unnamed.inject.Inject;

public class CustomTranslationProvider
	implements TranslationProvider {

	private final FileConfig config;
	@Inject
	public CustomTranslationProvider(final FileConfig config) {
		this.config = config;
	}

	@Override
	public String getTranslation(final Namespace namespace, final String key) {
		final var args = key.split("\\.");

		if (args.length == 2) { // Default cf errors
			return config.key("command.error." + args[1]);
		} else if (args[2].equals("subcommand")) {
			return config.key("command.error.subcommand");
		}

		return config.key(key);
	}
}
