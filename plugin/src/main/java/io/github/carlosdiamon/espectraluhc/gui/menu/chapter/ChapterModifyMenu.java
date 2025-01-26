package io.github.carlosdiamon.espectraluhc.gui.menu.chapter;

import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.Gui;
import io.github.carlosdiamon.espectraluhc.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;

@Singleton
public class ChapterModifyMenu
	extends AbstractMenu {

	@Inject private ChapterManager chapterManager;
	@Inject private Uhc uhc;

	public ChapterModifyMenu() {
		super("chapter-menu");
	}

	@Override
	public void openInventory(
		final @NotNull Player reference,
		final @Nullable BaseGui previousMenu
	) {
		final var gui = menuProvider.createMenu(this);
		menuProvider.menuFiller(gui, previousMenu, Material.GREEN_STAINED_GLASS_PANE);
		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);

		for (int currentId = 1; currentId <= uhc.finalChapter(); currentId++) {
			final var chapterGui = createChapterItem(reference, gui, currentId);

			gui.addItem(itemProvider.createGuiItem(
				"chapter",
				ComponentArgument.resolveObject(currentId),
				action -> chapterGui.open(reference))
			);
		}
		gui.open(reference);
	}

	private @NotNull Gui createChapterItem(
		@NotNull final Player player,
		@NotNull final Gui previous,
		final int chapterId
	) {
		final var gui = menuProvider.createMenu(
			"chapter-interface",
			ComponentArgument.resolveObject(chapterId),
			3
		);

		final var itemProvider = menuProvider.createItemStackProvider("chapter-interface");

		menuProvider.menuFiller(gui, previous, Material.GRAY_STAINED_GLASS_PANE);
		gui.setItem(
			12,
			itemProvider.createGuiItem(
				"content",
				action -> openItemsInventory(player, gui, chapterId))
		);
		gui.setItem(
			14,
			itemProvider.createGuiItem(
				"effects",
				action -> openEffectsInventory(player, gui, chapterId))
		);

		return gui;
	}

	private void openItemsInventory(
		@NotNull final Player player,
		@NotNull final Gui previous,
		final int chapterId
	) {
		final var itemProvider = menuProvider.createItemStackProvider("chapter-items");
		final var chapter = chapterManager.chapterOrCreate(chapterId);
		final var newItems = new ArrayList<>(chapter.items());
		final var gui = menuProvider.createStorage(
			"chapter-items",
			ComponentArgument.resolveObject(chapterId),
			6
		);

		menuProvider.paginatedFiller(gui, previous, Material.GREEN_STAINED_GLASS_PANE);

		gui.setDefaultClickAction(action -> {
			final var item = action.getCurrentItem();
			if (item == null) {
				return;
			}

			final var click = action.getClick();
			final var clickedInventory = action.getClickedInventory();
			final var slot = action.getSlot();

			if (clickedInventory == null) {
				return;
			}

			if (clickedInventory.getType() == InventoryType.PLAYER) {
				if (click.isRightClick()) {
					gui.addItem(item);
					newItems.add(item);
					gui.update();
				}
			} else {
				if (click.isLeftClick() && (slot > 9 && slot < 44)) {
					gui.removeItem(item);
					newItems.remove(item);
					gui.update();
				}
			}

			action.setCancelled(true);
		});

		gui.setCloseGuiAction(action -> {
			chapter.setItems(newItems);
			var existingChapter = chapterManager.chapter(chapterId);
			final var hasItems = !chapter.items().isEmpty();
			final var chapterExists = existingChapter != null;

			if (hasItems && !chapterExists) {
				chapterManager.addChapter(chapter);
			} else if (!hasItems && chapterExists) {
				chapterManager.removeChapter(chapterId);
			}

		});

		gui.addItem(chapter.items());

		gui.setItem(51, itemProvider.createGuiItem("clear", action -> {
			chapter.items().clear();
			gui.clearContent();
		}));

		gui.open(player);
	}

	private void openEffectsInventory(
		@NotNull final Player player,
		@NotNull final Gui previous,
		final int chapterId
	) {
		final var itemProvider = menuProvider.createItemStackProvider("chapter-effects");
		final var chapter = chapterManager.chapterOrCreate(chapterId);

		final var gui = menuProvider.createStorage(
			"chapter-effects",
			ComponentArgument.resolveObject(chapterId),
			6
		);

		gui.disableAllInteractions();

		menuProvider.paginatedFiller(gui, previous, Material.GREEN_STAINED_GLASS_PANE);

		final var itemEffects = chapter.effects().stream()
			.map(effect -> {
				final var item = new ItemStack(itemProvider.getMaterial("item"), effect.getAmplifier());
				final var resolver = ComponentArgument.resolveObject(
					Component.translatable(effect.getType().translationKey()),
					PluginUtil.formatTime(effect.getDuration() / 20)
				);

				final var meta = item.getItemMeta();
				meta.displayName(itemProvider.getDisplayName("item", resolver));
				meta.lore(itemProvider.getLore("item", resolver));

				if (meta instanceof PotionMeta potionMeta) {
					potionMeta.setColor(effect.getType().getColor());
				}

				item.setItemMeta(meta);
				item.addItemFlags(ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
				return item;
			}).toList();

		gui.setItem(51, itemProvider.createGuiItem("clear", action -> {
			chapter.effects().clear();
			gui.clearContent();
		}));


		gui.addItem(itemEffects);
		gui.open(player);
	}
}
