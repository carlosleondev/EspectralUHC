package io.github.carlosdiamon.espectraluhc.gui.menu.loot;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.loot.LootManager;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

public class LootMenu extends AbstractMenu {

	@Inject private GameConfigurationData data;
	@Inject private LootManager lootManager;

	public LootMenu() {
		super("loot");
	}


	@Override
	public void openInventory(final @NotNull Player reference, final @Nullable BaseGui previousMenu) {
		final var gui = menuProvider.createMenu(this);
		menuProvider.menuFiller(gui, previousMenu, Material.GREEN_STAINED_GLASS_PANE);

		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);

		gui.addItem(itemProvider.toggleBuilder("trident-drop", data.tridentDrop())
			                .action(data::tridentDrop)
			                .build()
		);

		lootManager.structures().forEach(structure -> {
			gui.addItem(itemProvider.toggleBuilder("loot-table", structure.isActive())
				            .resolver(active -> ComponentArgument.resolveObject(structure.name(), active))
				            .build()
			);
		});

		gui.open(reference);
	}
}
