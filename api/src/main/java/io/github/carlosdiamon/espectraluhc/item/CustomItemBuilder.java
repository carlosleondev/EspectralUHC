package io.github.carlosdiamon.espectraluhc.item;

import io.github.carlosdiamon.espectraluhc.config.CustomItemProvider;
import io.github.carlosdiamon.espectraluhc.item.action.ItemAction;
import io.github.carlosdiamon.espectraluhc.item.data.ItemData;
import io.github.carlosdiamon.espectraluhc.item.type.CraftItem;
import io.github.carlosdiamon.espectraluhc.item.type.InteractionItem;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public final class CustomItemBuilder {

	private final String identifier;
	private CustomItemProvider provider;
	private ItemAction action;

	public CustomItemBuilder(@NotNull final String identifier) {
		this.identifier = identifier;
	}

	public CustomItemBuilder setProvider(final CustomItemProvider provider) {
		this.provider = provider;
		return this;
	}

	public CustomItemBuilder setAction(final ItemAction action) {
		this.action = action;
		return this;
	}

	public @NotNull CraftItem craftItem(@NotNull final ItemData data) {
		Objects.requireNonNull(provider, "provider");
		return new CraftItem(identifier, provider, data, action);
	}

	public @NotNull InteractionItem interactionItem() {
		Objects.requireNonNull(provider, "provider");
		Objects.requireNonNull(action, "action");
		return new InteractionItem(identifier, provider, action);
	}

}
