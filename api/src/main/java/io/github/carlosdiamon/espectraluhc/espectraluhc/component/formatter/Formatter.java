package io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Formatter {

	@NotNull Component format(
		@NotNull final String message,
		@Nullable final Audience audience,
		@Nullable final TagResolver resolver
	);

	@NotNull Component format(
		@NotNull final String message,
		@Nullable final Audience audience
	);

	@NotNull Component format(
		@NotNull final String message,
		@Nullable final TagResolver resolver
	);

	@NotNull Component format(@NotNull final String message);

	@NotNull TagResolver resolver(@Nullable final Audience audience);

}
