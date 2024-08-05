package io.github.carlosdiamon.espectraluhc.gui.item;

import dev.triumphteam.gui.guis.GuiItem;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.gui.ItemStackProvider;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Function;

public abstract class ItemGuiBuilder<E> {

	protected final String keyItem;
	protected final ItemStackProvider provider;

	protected Function<E, TagResolver> resolver;
	@Nullable protected Consumer<E> consumer;

	public ItemGuiBuilder(
		@NotNull final String keyItem,
		@NotNull final ItemStackProvider provider
	) {
		this.keyItem = keyItem;
		this.provider = provider;
		this.consumer = null;
		this.resolver = ComponentArgument::resolveObject;
	}

	public @NotNull ItemGuiBuilder<E> resolver(@NotNull final Function<E, TagResolver> resolver) {
		this.resolver = resolver;
		return this;
	}

	public @NotNull ItemGuiBuilder<E> action(@NotNull final Consumer<E> consumer) {
		this.consumer = consumer;
		return this;
	}

	public @NotNull abstract GuiItem build();

}
