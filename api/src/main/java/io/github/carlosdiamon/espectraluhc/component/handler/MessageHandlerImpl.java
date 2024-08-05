package io.github.carlosdiamon.espectraluhc.component.handler;

import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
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
		audience.sendMessage(replacing(audience, key));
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
		send(audience, key, resolver);
		audience.playSound(sound);
	}

	@Override
	public void send(
		final @NotNull Audience audience,
		final @NotNull String key,
		final @NotNull TagResolver... resolver
	) {
		audience.sendMessage(replacing(audience, key, resolver));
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

	public @NotNull Component replacing(
		final @Nullable Audience audience,
		@NotNull final String key,
		@NotNull final TagResolver... resolver
	) {
		final var message = config.key(key);
		return formatter.format(message, audience, TagResolver.resolver(resolver));
	}

}
