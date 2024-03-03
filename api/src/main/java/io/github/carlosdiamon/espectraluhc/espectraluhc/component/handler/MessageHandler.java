package io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public interface MessageHandler {

	void send(
		@NotNull final Audience audience,
		@NotNull final String key
	);

	void send(
		@NotNull final Audience audience,
		@NotNull final String key,
		@Nullable final DecorationType decoration
	);

	void send(
		@NotNull final Audience audience,
		@NotNull final String key,
		@Nullable final DecorationType decoration,
		@NotNull final TagResolver ... resolver
	);

	void send(
		@NotNull final Collection<? extends Audience> audience,
		@NotNull final String key,
		@Nullable final DecorationType decoration,
		@NotNull final TagResolver ... resolver
	);

	@NotNull String get(@NotNull final String key);

	@NotNull Component replacing(
		@Nullable final Audience audience,
		@NotNull final String key,
		@NotNull final TagResolver ... resolver
	);

	@NotNull List<Component> replacingManyList(
		@Nullable final Audience audience,
		@NotNull final String key,
		@NotNull final TagResolver ... resolver
	);

}
