package io.github.carlosdiamon.espectraluhc.gui.item;

import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiItem;
import io.github.carlosdiamon.espectraluhc.gui.ItemStackProvider;
import io.github.carlosdiamon.espectraluhc.util.ChainIterator;
import org.jetbrains.annotations.NotNull;


public class ItemCollectionBuilder<E> extends ItemGuiBuilder<E> {

	private final ChainIterator<E> chain;

	public ItemCollectionBuilder(
		final @NotNull String keyItem,
		final @NotNull ItemStackProvider provider,
		final @NotNull ChainIterator<E> chain
	) {
		super(keyItem, provider);
		this.chain = chain;
	}

	@Override
	public @NotNull GuiItem build() {
		return provider.createGuiItem(
			keyItem,
			resolver.apply(chain.current()),
			action -> {
				final var item = action.getCurrentItem();

				if (item == null) {
					return;
				}

				final E current = action.getClick()
					                  .isRightClick() ?
				                  chain.next() :
				                  chain.previous();

				if (consumer != null) {
					consumer.accept(current);
				}

				final var res = resolver.apply(current);

				item.editMeta(meta -> {
					meta.displayName(provider.getDisplayName(keyItem, res));
					meta.lore(provider.getLore(keyItem, res));
				});

				final var gui = (BaseGui) action.getInventory().getHolder(); // is always BaseGui
				gui.updateItem(action.getSlot(), item);
			}
		);
	}
}
