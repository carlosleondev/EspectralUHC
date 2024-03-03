package io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument;

import net.kyori.adventure.text.minimessage.tag.Tag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface TagMap {
	@NotNull String name();

	// <name:field> in ComponentArgument.class
	void put(
		@NotNull final String field,
		@Nullable final Object object
	);

	void prePut(
		@NotNull final String field,
		@NotNull final String str
	);

	@NotNull Tag resolve(@NotNull final String field);
	@Nullable Tag get(@NotNull final String field);

}
