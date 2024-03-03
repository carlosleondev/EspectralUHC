package io.github.carlosdiamon.espectraluhc.espectraluhc.component;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ComponentArgument {

	public static TagResolver resolveObject(@Nullable final Object ... objects) {
		return TagResolver.resolver("argument", (holder, context) -> {
			final String argumentPosition = holder.pop().value();
			final int position = Integer.parseInt(argumentPosition);

			if (objects == null) {
				return Tag.selfClosingInserting(Component.empty());
			}

			if (position < 0 || position >= objects.length) {
				return Tag.selfClosingInserting(Component.text("<" + argumentPosition + ">"));
			}

			return Tag.selfClosingInserting(ComponentUtil.parserObject(objects[position]));
		});
	}

	public static TagResolver resolveObject(@NotNull final List<Object> objects) {
		return resolveObject(objects.toArray());
	}

	public static TagResolver resolve(@NotNull final TagArgument argument) {
		final var name = argument.holders().name();
		return resolve(name, argument);
	}

	public static TagResolver resolve(@NotNull final String name, @NotNull final TagArgument argument) {
		final var holders = argument.holders();
		return TagResolver.resolver(name, (holder, context) -> {
			final var argumentField = holder.pop().value();
			return holders.resolve(argumentField);
		});

	}



}
