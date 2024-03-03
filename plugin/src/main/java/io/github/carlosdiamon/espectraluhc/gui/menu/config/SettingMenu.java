package io.github.carlosdiamon.espectraluhc.gui.menu.config;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.loot.LootMenu;
import io.github.carlosdiamon.espectraluhc.uhc.GameService;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.List;

@Singleton
public class SettingMenu
	extends AbstractMenu {

	@Inject private GameConfigurationData data;
	@Inject private GameService gameService;
	@Inject private LootMenu lootMenu;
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

		final var levels = List.of(-1, 0, 1, 2);
		filler(gui, Material.GREEN_STAINED_GLASS_PANE);
		gui.setItem(6, 5 , createBackItem(player, previousMenu));
		createBooleanItem(gui, 11, "nether", data.netherEnabled(), nether -> data.netherEnabled(nether));
		createBooleanItem(gui, 13, "end", data.endEnabled(), end -> data.endEnabled(end));
		createBooleanItem(gui, 15, "nerf-strength", data.nerfStrength(), pvp -> data.nerfStrength(pvp));
		createBooleanItem(gui, 29, "nerf-bed", data.bedNerfEnabled(), bed -> data.bedNerfEnabled(bed));
		createOptionItem(gui, 31, "health", levels, data.levelEffect(), level -> gameService.healthEffect(player, level));
		gui.setItem(33, createItem("loot", action -> lootMenu.create(player, gui)));
		gui.open(player);
	}
}
