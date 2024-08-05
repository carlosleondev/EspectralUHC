package io.github.carlosdiamon.espectraluhc.gui;

import dev.triumphteam.gui.components.InteractionModifier;
import dev.triumphteam.gui.guis.BaseGui;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class PaginatedStorageGui
	extends BaseGui {

	private final List<ItemStack> content;

	private int currentPage;

	public PaginatedStorageGui(
		final int rows,
		@NotNull final String title,
		@NotNull final Set<InteractionModifier> interactionModifiers
	) {
		super(rows, title, interactionModifiers);
		this.content = new ArrayList<>();
		this.currentPage = 0;
	}

	public PaginatedStorageGui(
		final int rows,
		@NotNull final String title
	) {
		super(rows, title, EnumSet.noneOf(InteractionModifier.class)); // zzz
		this.content = new ArrayList<>();
		this.currentPage = 0;
	}

	public void addItem(@NotNull final ItemStack item) {
		var remainingAmount = item.getAmount();

		final var iterator = content.iterator();
		while (iterator.hasNext() && remainingAmount > 0) {
			final var it = iterator.next();
			final var itMaxSize = it.getMaxStackSize();
			if (!it.isSimilar(item)) {
				continue;
			}

			final var itAmount = it.getAmount();
			if (itAmount < itMaxSize) {
				var spaceLeft = itMaxSize - itAmount;
				var amountToAdd = Math.min(spaceLeft, remainingAmount);
				it.setAmount(itAmount + amountToAdd);
				remainingAmount -= amountToAdd;
			}
		}

		if (remainingAmount > 0) {
			var newItem = item.clone();
			newItem.setAmount(remainingAmount);
			content.add(newItem);
		}
	}

	public void addItem(@NotNull final Iterable<ItemStack> items) {
		items.forEach(this::addItem);
	}

	public void addItem(@NotNull final ItemStack... items) {
		for (final var item : items) {
			addItem(item);
		}
	}

	public void removeItem(@NotNull final ItemStack item) {
		content.remove(item);
	}

	@Override
	public void open(@NotNull final HumanEntity player) {
		open(player, 0);
	}

	public void open(
		@NotNull final HumanEntity player,
		final int pageNumber
	) {
		if (player.isSleeping() || pageNumber < 0 || pageNumber > getMaxPage()) {
			return;
		}

		getInventory().clear();

		populateGui();

		player.openInventory(getInventory());
	}

	public void next() {
		if (currentPage < getMaxPage()) {
			this.currentPage++;
			update();
		}
	}

	public void previous() {
		if (currentPage > 0) {
			this.currentPage--;
			update();
		}
	}

	public void update() {
		getInventory().clear();
		populateGui();
	}

	private void populateGui() {
		final var inventory = getInventory();
		super.getGuiItems()
			.forEach((slot, guiItem) -> inventory.setItem(slot, guiItem.getItemStack()));
		final var items = getPageItems(currentPage);

		var aux = 0;
		for (int slot = 0; aux < inventory.getSize() && aux < items.length; slot++) {
			final var item = inventory.getItem(slot);
			if (item != null) {
				continue;
			}
			inventory.setItem(slot, items[aux]);
			aux++;
		}
	}

	public int getMaxPage() {
		final var availableSlots = availableSlots();
		if (availableSlots < 1) {
			return 0;
		}
		return ((content.size() + availableSlots) / availableSlots) - 1;
	}

	private int availableSlots() {
		return (getRows() * 9) - super.getGuiItems()
			                         .size();
	}

	public @NotNull ItemStack[] getPageItems(final int page) {
		final var slots = availableSlots();

		if (slots < 1) {
			throw new IllegalArgumentException("No space available to place the inventory items.");
		}

		if (page > getMaxPage()) {
			return new ItemStack[0];
		}

		final var pageItems = new ArrayList<ItemStack>();
		var startIndex = page * slots;
		var endIndex = Math.min(startIndex + slots, content.size());

		for (int index = startIndex; index < endIndex; index++) {
			pageItems.add(content.get(index));
		}

		return pageItems.toArray(new ItemStack[0]);
	}

	public void clearContent() {
		this.content.clear();
		update();
	}

	public @NotNull List<ItemStack> content() {
		return content;
	}

	public int currentPage() {
		return currentPage + 1;
	}
}
