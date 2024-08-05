package io.github.carlosdiamon.espectraluhc.gui;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.components.GuiAction;
import dev.triumphteam.gui.guis.GuiItem;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import io.github.carlosdiamon.espectraluhc.gui.item.ToggleItemBuilder;
import io.github.carlosdiamon.espectraluhc.gui.item.ItemCollectionBuilder;
import io.github.carlosdiamon.espectraluhc.item.data.ItemDataReader;
import io.github.carlosdiamon.espectraluhc.util.ChainIterator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public class ItemStackProvider {

	private static final String ITEM_FORMAT = "%s.items.%s";
	private static final String ITEM_NAME_FORMAT = ITEM_FORMAT + ".name";
	private static final String ITEM_MATERIAL_FORMAT = ITEM_FORMAT + ".material";
	private static final String ITEM_LORE_FORMAT = ITEM_FORMAT + ".lore";

	private final ItemDataReader reader;

	private final String keyMenu;

	public ItemStackProvider(
		@NotNull final String keyMenu,
		@NotNull final Formatter formatter,
		@NotNull final FileConfig fileConfig
	) {
		this.keyMenu = keyMenu;
		this.reader = new ItemDataReader(fileConfig, formatter);
	}

	public @NotNull GuiItem createGuiItem(
		@NotNull final String keyItem,
		@Nullable final TagResolver resolver
	) {
		return createGuiItem(keyItem, resolver, null);
	}

	public @NotNull GuiItem createGuiItem(
		@NotNull final String keyItem,
		@Nullable final TagResolver resolver,
		@Nullable final GuiAction<InventoryClickEvent> action
	) {
		final var builder = ItemBuilder.from(getMaterial(keyItem))
			                    .name(getDisplayName(keyItem, resolver))
			                    .lore(getLore(keyItem, resolver))
			                    .flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);

		return (action != null) ?
		       builder.asGuiItem(action) :
		       builder.asGuiItem();
	}

	public @NotNull <E> ItemCollectionBuilder<E> collectionBuilder(
		@NotNull final String keyItem,
		@NotNull final Collection<E> values,
		@NotNull final E value
	) {
		final var chain = new ChainIterator<>(values, value);
		return new ItemCollectionBuilder<>(keyItem, this, chain);
	}

	public @NotNull ToggleItemBuilder toggleBuilder(
		@NotNull final String keyItem,
		final boolean value
	) {
		return new ToggleItemBuilder(keyItem, this, value);
	}

	public @NotNull ToggleItemBuilder toggleBuilder(@NotNull final String keyItem) {
		return new ToggleItemBuilder(keyItem, this);
	}

	public @NotNull GuiItem createGuiItem(
		@NotNull final String keyItem,
		@NotNull final GuiAction<InventoryClickEvent> action
	) {
		return createGuiItem(keyItem, null, action);
	}

	public void glow(
		@NotNull final ItemMeta meta,
		boolean glow
	) {
		if (glow) {
			meta.addEnchant(Enchantment.LURE, 1, false);
		} else {
			for (final var enchantment : meta.getEnchants()
				                             .keySet()) {
				meta.removeEnchant(enchantment);
			}
		}
	}

	public @NotNull Component getDisplayName(
		@NotNull final String keyItem,
		@Nullable final TagResolver resolver
	) {
		return reader.getDisplayName(ITEM_NAME_FORMAT.formatted(keyMenu, keyItem), resolver);
	}

	public @NotNull List<Component> getLore(
		@NotNull final String keyItem,
		@Nullable final TagResolver resolver
	) {
		return reader.getLore(ITEM_LORE_FORMAT.formatted(keyMenu, keyItem), resolver);
	}

	public @NotNull Material getMaterial(@NotNull final String keyItem) {
		return reader.getMaterial(ITEM_MATERIAL_FORMAT.formatted(keyMenu, keyItem));
	}

}
