package io.github.carlosdiamon.gui.menu.world;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.gui.AbstractMenu;
import io.github.carlosdiamon.uhc.setting.GameSetting;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class WorldMenu extends AbstractMenu {

	private static final Component NOT_IMPLEMENTED = Component.text("No Implement", NamedTextColor.RED);
	@Inject private GameSetting setting;
	public WorldMenu() {
		super("world", "uhc.host");
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var gui = createGui(player);
		defaultFiller(gui, Material.GREEN_STAINED_GLASS_PANE);
		gui.setItem(6, 5, createBackItem(player, previousMenu));
		gui.setItem(20, createOptionItem("size", setting.borderSize()));
		gui.setItem(22, createItem("close", action -> action.getWhoClicked().sendMessage(NOT_IMPLEMENTED)));
		gui.setItem(24, createOptionItem("random-location", setting.randomLocation()));
		gui.open(player);
	}
}
