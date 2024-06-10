package io.github.carlosdiamon.espectraluhc.component.handler;

import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class MessageHandlerImpl
	implements MessageHandler {

	private final Formatter formatter;
	private final FileConfig config;
	private final Executor executor;

	public MessageHandlerImpl(
		final @NotNull Formatter formatter,
		final @NotNull FileConfig config,
		final @NotNull Executor executor
	) {
		this.formatter = formatter;
		this.config = config;
		this.executor = executor;
	}

	@Override
	public void send(
		@NotNull final Audience audience,
		@NotNull final String key
	) {
		final var msg = get(key);
		audience.sendMessage(formatter.format(msg, audience, null));
	}

	@Override
	public void send(
		@NotNull final Audience audience,
		@NotNull final String key,
		@NotNull final DecorationType decoration
	) {
		send(audience, key);
		audience.playSound(decoration.sound());
	}

	@Override
	public void send(
		@NotNull final Audience audience,
		@NotNull final String key,
		@NotNull final DecorationType decoration,
		@NotNull final TagResolver... resolver
	) {
		send(audience, key, decoration.sound(), resolver);
	}

	@Override
	public void send(
		final @NotNull Audience audience,
		final @NotNull String key,
		final @NotNull Sound sound,
		final @NotNull TagResolver... resolver
	) {
		audience.sendMessage(replacing(audience, key, resolver));
		audience.playSound(sound);
	}

	@Override
	public void send(
		final @NotNull Audience audience,
		final @NotNull String key,
		final @NotNull TagResolver... resolver
	) {
		final var msg = get(key);
		audience.sendMessage(formatter.format(msg, audience, TagResolver.resolver(resolver)));
	}

	@Override
	public void send(
		@NotNull final Collection<? extends Audience> audience,
		@NotNull final String key,
		@NotNull final DecorationType decoration,
		@NotNull final TagResolver... resolver
	) {
		send(audience, key, decoration.sound(), resolver);
	}

	@Override
	public void send(
		final @NotNull Collection<? extends Audience> audience,
		final @NotNull String key,
		final @Nullable Sound sound,
		final @NotNull TagResolver... resolver
	) {
		if (audience.isEmpty()) {
			return;
		}

		CompletableFuture.runAsync(() -> {
			if (sound == null) {
				audience.forEach(aud -> send(aud, key, resolver));
			} else {
				audience.forEach(aud -> send(aud, key, sound, resolver));
			}
		}, executor);
	}

	@Override
	public void send(
		final @NotNull Collection<? extends Audience> audience,
		final @NotNull String key,
		final @NotNull TagResolver... resolver
	) {
		if (audience.isEmpty()) {
			return;
		}

		CompletableFuture.runAsync(
			() -> audience.forEach(aud -> send(aud, key, resolver)),
			executor);
	}

	@Override
	public @NotNull String get(@NotNull final String key) {
		return config.key(key);
	}

	@Override
	public @NotNull Component replacing(
		final @Nullable Audience audience,
		final @NotNull String key,
		final @NotNull TagResolver... resolver
	) {
		final var message = get(key);
		return formatter.format(message, audience, TagResolver.resolver(resolver));
	}

	@Override
	public @NotNull List<Component> replacingManyList(
		final @Nullable Audience audience,
		final @NotNull String key,
		final @NotNull TagResolver... resolver
	) {
		final var messages = config.keyList(key);
		if (messages.isEmpty()) {
			return Collections.emptyList();
		}
		final var components = new ArrayList<Component>(messages.size());
		for (final var msg : messages) {
			final var comp = formatter.format(msg, audience, TagResolver.resolver(resolver));
			components.add(comp.decoration(TextDecoration.ITALIC, false)); // italic for lore :v
		}
		return components;
	}
}
