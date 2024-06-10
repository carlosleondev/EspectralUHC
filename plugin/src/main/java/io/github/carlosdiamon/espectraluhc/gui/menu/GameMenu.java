package io.github.carlosdiamon.espectraluhc.gui.menu;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.gui.menu.config.SettingMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.world.WorldMenu;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.chapter.ChapterMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.config.ConfigMenu;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class GameMenu extends AbstractMenu {

	private static final Component IMPLEMENT = Component.text("No Implement", NamedTextColor.RED);
	@Inject private ChapterMenu chapterMenu;
	@Inject private ConfigMenu configMenu;
	@Inject private SettingMenu settingMenu;
	@Inject private WorldMenu worldMenu;

	public GameMenu() {
		super("uhc", "host");
	}

	@Override
	public void create(final @NotNull Player player) {
		final var gui = createGui(player);
		gui.setItem(11, createItem("config", action -> configMenu.create(player, gui)));
		gui.setItem(13, createItem("chapter", action -> chapterMenu.create(player, gui)));
		gui.setItem(15, createItem("scenarios", action -> action.getWhoClicked().sendMessage(IMPLEMENT)));
		gui.setItem(30, createItem("settings", action -> settingMenu.create(player, gui)));
		gui.setItem(32, createItem("world", action -> worldMenu.create(player, gui)));
		gui.open(player);
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		create(player);
	}

}
