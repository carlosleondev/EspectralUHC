package io.github.carlosdiamon.gui.menu.config;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.gui.AbstractMenu;
import io.github.carlosdiamon.uhc.setting.GameSetting;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class SettingMenu
	extends AbstractMenu {

	@Inject private GameSetting setting;
	public SettingMenu() {
		super("settings", "uhc.host");
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var gui = createGui(player);
		defaultFiller(gui, Material.GREEN_STAINED_GLASS_PANE);
		gui.setItem(6, 5 , createBackItem(player, previousMenu));
		gui.setItem(11, createOptionItem("nether", setting.netherEnabled()));
		gui.setItem(13, createOptionItem("end", setting.endEnabled()));
		gui.setItem(15, createOptionItem("nerf-strength", setting.nerfStrength()));
		gui.setItem(29, createOptionItem("nerf-bed", setting.bedNerfEnabled()));
		gui.setItem(31, createOptionItem("trident-drop", setting.tridentDrop()));
		gui.setItem(33, createOptionItem("apple-rate", setting.appleRateEnabled()));
		gui.open(player);
	}
}
