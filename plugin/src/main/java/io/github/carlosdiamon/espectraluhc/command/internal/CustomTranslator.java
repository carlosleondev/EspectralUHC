package io.github.carlosdiamon.espectraluhc.command.internal;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgumentLike;
import org.bukkit.command.CommandSender;
import team.unnamed.commandflow.Namespace;
import team.unnamed.commandflow.translator.TranslationProvider;
import team.unnamed.commandflow.translator.Translator;
import team.unnamed.inject.Inject;

import java.util.function.Function;

import static team.unnamed.commandflow.bukkit.BukkitCommonConstants.SENDER_NAMESPACE;

public class CustomTranslator implements Translator {

	private TranslationProvider provider;
	private final Formatter formatter;

	@Inject
	public CustomTranslator(
		final CustomTranslationProvider provider,
		final Formatter formatter
	) {
		this.provider = provider;
		this.formatter = formatter;
	}

	@Override
	public Component translate(final Component component, final Namespace namespace) {
		if (!(component instanceof TranslatableComponent translatable)) {
			return component;
		}

		final var message = provider.getTranslation(namespace, translatable.key());

		final var sender = namespace.getObject(
			CommandSender.class,
			SENDER_NAMESPACE
		);

		final var arguments = translatable.arguments().stream()
			                      .map(TranslationArgumentLike::asComponent)
			                      .toList();

		return formatter.format(message, sender, ComponentArgument.resolveObject(arguments));
	}

	@Override
	public void setProvider(final TranslationProvider translationProvider) {
		this.provider = translationProvider;
	}

	@Override
	public void setConverterFunction(final Function<String, Component> function) {

	}
}
