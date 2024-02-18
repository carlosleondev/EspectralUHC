package io.github.carlosdiamon.gui.menu.chapter;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.StorageGui;
import io.github.carlosdiamon.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.gui.AbstractMenu;
import io.github.carlosdiamon.uhc.setting.ChapterSetting;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.Arrays;

@Singleton
public class ChapterModifyMenu
	extends AbstractMenu {

	@Inject ChapterManager manager;
	@Inject ChapterSetting setting;

	public ChapterModifyMenu() {
		super("chapter-menu", "uhc.host");
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var paginated = createPaginatedGui(player);
		backFiller(paginated, player, previousMenu);
		for (int i = 1; i <= setting.finalChapter(); i++) {
			final var chapterId = i;
			final var resolver = Placeholder.parsed("chapter", String.valueOf(chapterId));
			paginated.addItem(createItem("chapter", resolver, chapterId, action -> {
				final var chapterGui = new ChapterInstance(
					chapterId,
					manager,
					messageHandler.replacing(player,
					                         "chapter-menu.items.chapter.name",
					                         resolver));
				final var subGui = chapterGui.create();

				final var item = createBackItem(player, previousMenu);
				item.getItemStack().editMeta(meta -> meta.setCustomModelData(69));

				subGui.setItem(4, 1, item);
				subGui.open(player);
			}));
		}
		paginated.open(player);
	}

	public record ChapterInstance(
		int chapterId,
		ChapterManager manager,
		Component title
	) {

		public Gui create() {
			final var storage = Gui.gui()
				                    .title(title)
				                    .rows(4)
				                    .disableItemDrop()
				                    .create();
			storage.setDefaultClickAction(action -> {
				final var item = action.getCurrentItem();

				if (item == null || !item.hasItemMeta()) {
					return;
				}

				action.setCancelled(item.getItemMeta()
					                    .hasCustomModelData());
			});

			final var chapter = manager.chapters()
				                    .getChapter(chapterId);

			if (chapter != null && chapter.items()
				                       .size() > 0) {
				storage.addItem(chapter.items()
					                .stream()
					                .map(item -> ItemBuilder.from(item)
						                             .asGuiItem())
					                .toArray(
						                GuiItem[]::new));
			}

			storage.setCloseGuiAction(action -> {
				final var items = Arrays.stream(storage.getInventory()
					                                .getContents())
					                  .filter(item -> {
						                  if (item == null) {
							                  return false;
						                  }
						                  if (!item.hasItemMeta()) {
							                  return true;
						                  }
						                  return !item.getItemMeta()
							                          .hasCustomModelData();
					                  })
					                  .toList();

				if (items.isEmpty()) {
					return;
				}

				final var ref = manager.chapters()
					                .getChapter(chapterId);
				if (ref == null) {
					manager.chapters()
						.addChapter(new Chapter(chapterId, items));
				} else {
					ref.items(items);
				}
			});

			return storage;
		}
	}
}
