package io.github.carlosdiamon.espectraluhc.util;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class InventoryUtil {

	private InventoryUtil() {}

	public static void addItemsOrDrop(
		@NotNull final Player player,
		@NotNull final ItemStack item
	) {
		final var inventory = player.getInventory();

		final var unplacedItems = inventory.addItem(item);
		if (unplacedItems.isEmpty()) {
			return;
		}

		final var location = player.getLocation();

		for (final var itemStack : unplacedItems.values()) {
			location.getWorld().dropItemNaturally(location, itemStack);
		}

	}

	public static void addItemsOrDrop(
		@NotNull final Player player,
		@NotNull final Iterable<ItemStack> items
	) {
		items.forEach(item -> addItemsOrDrop(player, item));
	}

	public static List<String> itemsToBase64(@Nullable final ItemStack[] items) {
		if (items == null) {
			return Collections.emptyList();
		}
		final var list = new ArrayList<String>(items.length);
		for (final var item : items) {
			if (item == null) {
				continue;
			}
			list.add(Base64Coder.encodeLines(item.serializeAsBytes()));
		}
		return list;
	}

	public static List<String> itemsToBase64(@Nullable final Collection<ItemStack> items) {
		if (items == null) {
			return Collections.emptyList();
		}
		final var list = new ArrayList<String>(items.size());
		for (final var item : items) {
			if (item == null) {
				continue;
			}
			list.add(Base64Coder.encodeLines(item.serializeAsBytes()));
		}
		return list;
	}

	public static List<ItemStack> itemsFromBase64(@Nullable final List<String> base64) {
		if (base64 == null) {
			return Collections.emptyList();
		}
		final var items = new ArrayList<ItemStack>(base64.size());
		for (final var s : base64) {
			final var bytes = Base64Coder.decodeLines(s);
			final var item = ItemStack.deserializeBytes(bytes);
			items.add(item);
		}
		return items;
	}

	public static ItemStack itemFromBase64(@NotNull final String base64) {
		final var bytes = Base64Coder.decodeLines(base64);
		return ItemStack.deserializeBytes(bytes);
	}

}
