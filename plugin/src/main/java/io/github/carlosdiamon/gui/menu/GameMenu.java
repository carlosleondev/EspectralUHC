package io.github.carlosdiamon.gui.menu;

import dev.triumphteam.gui.guis.GuiItem;
import io.github.carlosdiamon.gui.AbstractMenu;
import io.github.carlosdiamon.gui.menu.chapter.ChapterMenu;
import io.github.carlosdiamon.gui.menu.config.ConfigMenu;
import io.github.carlosdiamon.gui.menu.config.SettingMenu;
import io.github.carlosdiamon.gui.menu.team.TeamMenu;
import io.github.carlosdiamon.gui.menu.world.WorldMenu;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.InjectAll;
import team.unnamed.inject.Singleton;

@Singleton
@InjectAll
public class GameMenu extends AbstractMenu {

	private static final Component IMPLEMENT = Component.text("No Implement", NamedTextColor.RED);
	private ChapterMenu chapterMenu;
	private ConfigMenu configMenu;
	private SettingMenu settingMenu;
	private WorldMenu worldMenu;
	public GameMenu() {
		super("uhc", "uhc.host");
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

	public ItemStack createItem() {
		return createItem("item_name", action -> create((Player) action.getWhoClicked())).getItemStack();
	}

}
