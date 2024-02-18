package io.github.carlosdiamon.gui.menu.chapter;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.gui.AbstractMenu;
import io.github.carlosdiamon.uhc.setting.ChapterSetting;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class ChapterMenu extends AbstractMenu {

	@Inject private ChapterModifyMenu modifyMenu;
	@Inject private ChapterSetting settings;

	public ChapterMenu() {
		super("chapter", "uhc.host");
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}
	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var gui = createGui(player);

		gui.getFiller().fillBottom(ItemBuilder.from(Material.GREEN_STAINED_GLASS_PANE).name(
			Component.empty()).asGuiItem()
		);

		gui.setItem(6, 5, createBackItem(player, previousMenu));
		gui.setItem(19, createOptionItem("time", settings.durationChapter()));
		gui.setItem(21, createOptionItem("pvp", settings.pvpChapter()));
		gui.setItem(23, createOptionItem("health", settings.doubleHealthChapter()));
		gui.setItem(25, createItem("chapter-menu", action -> {
			modifyMenu.create((Player) action.getWhoClicked(), gui);
		}));

		gui.open(player);
	}

}
