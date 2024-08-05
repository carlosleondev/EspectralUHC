package io.github.carlosdiamon.espectraluhc.gui.menu.config;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.game.GameInfoMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.team.TeamMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class ConfigMenu
	extends AbstractMenu {

	@Inject private TeamMenu teamMenu;
	@Inject private GameInfoMenu gameInfoMenu;

	public ConfigMenu() {
		super("config");
	}

	@Override
	public void openInventory(final @NotNull Player reference, final @Nullable BaseGui previousMenu) {
		final var gui = menuProvider.createMenu(this);
		menuProvider.bottomFiller(gui, previousMenu, Material.GREEN_STAINED_GLASS_PANE);

		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);

		gui.setItem(12, itemProvider.createGuiItem("team", action -> teamMenu.openInventory(reference, gui)));
		gui.setItem(14, itemProvider.createGuiItem("info", action -> gameInfoMenu.openInventory(reference, previousMenu)));
		gui.setItem(29, itemProvider.createGuiItem("vanilla", action -> reference.sendMessage(NO_IMPLEMENT)));
		gui.setItem(33, itemProvider.createGuiItem("music", action -> reference.sendMessage(NO_IMPLEMENT)));
		gui.open(reference);
	}
}
