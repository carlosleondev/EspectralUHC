package io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DefaultFormatter
	implements Formatter {

	@Override
	public @NotNull Component format(
		final @NotNull String message,
		final @Nullable Audience audience,
		final @Nullable TagResolver resolver
	) {
		if (resolver == null) {
			return format(message);
		}

		return MiniMessage.miniMessage()
			       .deserialize(message, resolver);
	}

	@Override
	public @NotNull Component format(
		final @NotNull String message,
		final @Nullable Audience audience
	) {
		return format(message);
	}

	@Override
	public @NotNull Component format(
		final @NotNull String message,
		final @Nullable TagResolver resolver
	) {
		return (resolver == null) ?
		       format(message) :
		       MiniMessage.miniMessage()
			       .deserialize(message, resolver);
	}

	@Override
	public @NotNull Component format(final @NotNull String message) {
		return MiniMessage.miniMessage()
			       .deserialize(message);
	}

	@Override
	public @NotNull TagResolver resolver(final @Nullable Audience audience) {
		return TagResolver.empty();
	}
}
