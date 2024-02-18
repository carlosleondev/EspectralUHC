package io.github.carlosdiamon.command.internal;

import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import me.fixeddev.commandflow.Namespace;
import me.fixeddev.commandflow.translator.TranslationProvider;
import me.fixeddev.commandflow.translator.Translator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.function.Function;

public class CustomTranslator implements Translator {

	private TranslationProvider provider;
	private Formatter formatter;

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
		return formatter.format(translation);

	}

	@Override
	public void setProvider(final TranslationProvider provider) {
		this.provider = provider;
	}

	public void setFormatter(final Formatter formatter) {
		this.formatter = formatter;
	}

	@Override
	public void setConverterFunction(final Function<String, TextComponent> stringToComponent) {
		// ???
	}

}
