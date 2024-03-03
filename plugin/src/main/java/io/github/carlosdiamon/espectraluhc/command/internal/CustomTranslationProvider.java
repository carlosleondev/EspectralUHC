package io.github.carlosdiamon.espectraluhc.command.internal;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import me.fixeddev.commandflow.Namespace;
import me.fixeddev.commandflow.translator.TranslationProvider;
import team.unnamed.inject.Inject;

public class CustomTranslationProvider
	implements TranslationProvider {

	private final MessageHandler messageHandler;
	@Inject
	public CustomTranslationProvider(final MessageHandler messageHandler) {
		this.messageHandler = messageHandler;
	}

	@Override
	public String getTranslation(final Namespace namespace, final String key) {
		return messageHandler.get(key);
	}

}
