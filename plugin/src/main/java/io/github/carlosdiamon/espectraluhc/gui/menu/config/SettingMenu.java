package io.github.carlosdiamon.espectraluhc.gui.menu.config;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.loot.LootMenu;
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
	@Inject private LootMenu lootMenu;
	public SettingMenu() {
		super("settings");
	}

	@Override
	public void openInventory(final @NotNull Player reference, final @Nullable BaseGui previousMenu) {
		final var gui = menuProvider.createMenu(this);
		menuProvider.menuFiller(gui, previousMenu, Material.GREEN_STAINED_GLASS_PANE);

		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);

		gui.setItem(11, itemProvider.toggleBuilder("nether", data.netherEnabled())
			                .action(data::netherEnabled)
			                .build()
		);
		gui.setItem(13, itemProvider.toggleBuilder("end", data.netherEnabled())
			                .action(data::endEnabled)
			                .build()
		);
		gui.setItem(15, itemProvider.toggleBuilder("nerf-strength", data.netherEnabled())
			                .action(data::nerfStrength)
			                .build()
		);
		gui.setItem(29, itemProvider.toggleBuilder("nerf-bed", data.netherEnabled())
			                .action(data::bedNerfEnabled)
			                .build()
		);

		final var levels = List.of(-1, 0, 1, 2);

		gui.setItem(31, itemProvider.collectionBuilder("health", levels, data.levelEffect())
			                .action(data::levelEffect)
			                .build()
		);

		gui.setItem(33, itemProvider.createGuiItem("loot", action -> lootMenu.openInventory(reference, gui)));

		gui.open(reference);
	}
}
