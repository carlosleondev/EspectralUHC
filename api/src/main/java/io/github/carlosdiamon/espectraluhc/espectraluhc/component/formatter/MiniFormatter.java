package io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter;

import io.github.miniplaceholders.api.MiniPlaceholders;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MiniFormatter
	implements Formatter {

	@Override
	public @NotNull Component format(
		final @NotNull String message,
		final @Nullable Audience audience,
		final @Nullable TagResolver resolver
	) {
		if (resolver == null) {
			return format(message, audience);
		} else if (audience == null) {
			return format(message, resolver);
		}
		return MiniMessage.miniMessage()
			       .deserialize(message, resolver(audience), resolver);
	}

	@Override
	public @NotNull Component format(
		final @NotNull String message,
		final @Nullable Audience audience
	) {
		return MiniMessage.miniMessage()
			       .deserialize(message, resolver(audience));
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
			       .deserialize(message, MiniPlaceholders.getGlobalPlaceholders());
	}

	@Override
	public @NotNull TagResolver resolver(final @Nullable Audience audience) {
		return (audience != null) ?
		       MiniPlaceholders.getAudienceGlobalPlaceholders(audience) :
		       MiniPlaceholders.getGlobalPlaceholders();
	}
}
