package io.github.carlosdiamon.espectraluhc.command.internal;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter.Formatter;
import me.fixeddev.commandflow.Namespace;
import me.fixeddev.commandflow.translator.TranslationProvider;
import me.fixeddev.commandflow.translator.Translator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgumentLike;

import java.util.function.Function;

public class CustomTranslator implements Translator {

	private TranslationProvider provider;
	private final Formatter formatter;

	public CustomTranslator(final TranslationProvider provider, final Formatter formatter) {
		this.provider = provider;
		this.formatter = formatter;
	}

	@Override
	public Component translate(final Component component, final Namespace namespace) {
		if (!(component instanceof TranslatableComponent translatable)) {
			return component;
		}
		final var translation = provider.getTranslation(namespace, translatable.key());

		final var arguments = translatable.arguments().stream()
			                      .map(TranslationArgumentLike::asComponent)
			                      .toList();

		return formatter.format(translation, ComponentArgument.resolveObject(arguments));
	}

	@Override
	public void setProvider(final TranslationProvider provider) {
		this.provider = provider;
	}
	@Override
	public void setConverterFunction(final Function<String, TextComponent> stringToComponent) {
		// ???
	}

}
