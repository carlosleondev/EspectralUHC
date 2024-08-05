package io.github.carlosdiamon.espectraluhc.gui.item;

import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiItem;
import io.github.carlosdiamon.espectraluhc.gui.ItemStackProvider;
import org.jetbrains.annotations.NotNull;

public class ToggleItemBuilder
	extends ItemGuiBuilder<Boolean> {

	private boolean glow;
	private boolean value;

	public ToggleItemBuilder(
		@NotNull final String keyItem,
		@NotNull final ItemStackProvider provider,
		final boolean value
	) {
		super(keyItem, provider);
		this.glow = true;
		this.value = value;
	}

	public ToggleItemBuilder(
		final @NotNull String keyItem,
		final @NotNull ItemStackProvider provider
	) {
		this(keyItem, provider, true);
	}

	public @NotNull ToggleItemBuilder glowEffect(final boolean glow) {
		this.glow = glow;
		return this;
	}

	@Override
	@NotNull
	public GuiItem build() {
		final var guiItem = provider.createGuiItem(
			keyItem,
			resolver.apply(value),
			action -> {

				final var item = action.getCurrentItem();

				if (item == null) {
					return;
				}

				this.value = !value;

				if (consumer != null) {
					consumer.accept(value);
				}

				final var res = resolver.apply(value);

				item.editMeta(meta -> {
					meta.displayName(provider.getDisplayName(keyItem, res));
					provider.glow(meta, value);
					meta.lore(provider.getLore(keyItem, res));
				});

				final var gui = (BaseGui) action.getInventory().getHolder();
				gui.updateItem(action.getSlot(), item);

			}
		);

		if (glow) {
			guiItem.getItemStack()
				.editMeta(meta -> provider.glow(meta, value));
		}

		return guiItem;
	}
}
