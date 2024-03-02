package io.github.carlosdiamon.espectraluhc.component.argument;

import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class TagMapImpl
	implements TagMap {

	private final String name;
	private final Map<String, Tag> map;

	public TagMapImpl(@NotNull final String name) {
		this.name = name;
		this.map = new HashMap<>();
	}

	public TagMapImpl(
		@NotNull final String name,
		final int initCapacity
	) {
		this.name = name;
		this.map = new HashMap<>(initCapacity);
	}

	@Override
	public @NotNull String name() {
		return name;
	}

	@Override
	public void put(final @NotNull String field, final @Nullable Object object) {
		map.put(field, Tag.selfClosingInserting(ComponentUtil.parserObject(object)));
	}

	@Override
	public void prePut(final @NotNull String field, final @NotNull String str) {
		map.put(field, Tag.preProcessParsed(str));
	}

	@Override
	public @NotNull Tag resolve(final @NotNull String field) {
		final var tag = map.get(field);

		if (tag == null) {
			return Tag.selfClosingInserting(Component.text("<" + field + ">"));
		}

		return tag;
	}

	@Override
	public @Nullable Tag get(final @NotNull String field) {
		return map.get(field);
	}

}
