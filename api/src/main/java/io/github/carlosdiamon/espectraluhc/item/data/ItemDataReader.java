package io.github.carlosdiamon.espectraluhc.item.data;

import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemDataReader {

	private final FileConfig config;
	private final Formatter formatter;

	public ItemDataReader(
		final FileConfig config,
		final Formatter formatter
	) {
		this.config = config;
		this.formatter = formatter;
	}

	public @NotNull Component getDisplayName(
		@NotNull final String field,
		@Nullable final TagResolver resolver
	) {
		return formatter.format(config.key(field), resolver).decoration(TextDecoration.ITALIC, false);
	}

	public @NotNull Component getDisplayName(@NotNull final String field) {
		return getDisplayName(config.key(field), null);
	}

	public @NotNull List<Component> getLore(
		@NotNull final String field,
		@Nullable final TagResolver resolver
	) {
		return config.keyList(field)
			       .stream()
			       .map(str -> formatter.format(str, resolver)
				                   .decoration(TextDecoration.ITALIC, false))
			       .toList();
	}

	public @NotNull List<Component> getLore(@NotNull final String field) {
		return getLore(field, null);
	}

	public @NotNull Material getMaterial(@NotNull final String field) {
		return config.material(field);
	}

}
