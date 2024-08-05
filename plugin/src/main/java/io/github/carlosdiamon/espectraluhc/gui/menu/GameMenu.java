package io.github.carlosdiamon.espectraluhc.gui.menu;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.chapter.ChapterMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.config.SettingMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.world.WorldMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.config.ConfigMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class GameMenu
	extends AbstractMenu {

	@Inject private ChapterMenu chapterMenu;
	@Inject private ConfigMenu configMenu;
	@Inject private SettingMenu settingMenu;
	@Inject private WorldMenu worldMenu;

	public GameMenu() {
		super("uhc");
	}

	@Override
	public void openInventory(@NotNull final Player reference) {
		final var gui = menuProvider.createMenu(this);
		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);
		menuProvider.borderFiller(gui, Material.GREEN_STAINED_GLASS_PANE);
		gui.setItem(11, itemProvider.createGuiItem("config", action -> configMenu.openInventory(reference, gui)));
		gui.setItem(13, itemProvider.createGuiItem("chapter", action -> chapterMenu.openInventory(reference, gui)));
		gui.setItem(15, itemProvider.createGuiItem("scenarios", action -> reference.sendMessage(NO_IMPLEMENT)));
		gui.setItem(30, itemProvider.createGuiItem("settings", action -> settingMenu.openInventory(reference, gui)));
		gui.setItem(32, itemProvider.createGuiItem("world", action -> worldMenu.openInventory(reference, gui)));

		gui.open(reference);
	}

	@Override
	public void openInventory(
		@NotNull final Player reference,
		@Nullable final BaseGui previousMenu
	) {
		openInventory(reference);
	}
}
