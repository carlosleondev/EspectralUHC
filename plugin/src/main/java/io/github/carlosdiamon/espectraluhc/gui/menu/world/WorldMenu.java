package io.github.carlosdiamon.espectraluhc.gui.menu.world;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.teleport.LocationService;
import io.github.carlosdiamon.espectraluhc.teleport.service.EdgesLocationService;
import io.github.carlosdiamon.espectraluhc.teleport.service.ScatterLocationService;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.world.config.WorldConfig;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.List;

@Singleton
public class WorldMenu extends AbstractMenu {

	@Inject private GameConfigurationData data;
	@Inject private ConfigHandler<WorldConfig> configHandler;
	private final List<LocationService> services;
	@Inject
	public WorldMenu(
		EdgesLocationService edgesLocationService,
		ScatterLocationService scatterLocationService
	) {
		super("world");
		services = List.of(edgesLocationService, scatterLocationService);
	}

	@Override
	public void openInventory(final @NotNull Player reference, final @Nullable BaseGui previousMenu) {
		final var gui = menuProvider.createMenu(this);
		menuProvider.menuFiller(gui, previousMenu, Material.GREEN_STAINED_GLASS_PANE);
		final var config = configHandler.get();
		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);
		gui.setItem(21, itemProvider.collectionBuilder("size", config.borderSizes(), data.borderSize())
			                .action(data::borderSize)
			                .build()
		);

		gui.setItem(23, itemProvider.collectionBuilder("random-location", services, data.randomLocation())
			                .action(data::randomLocation)
			                .build()
		);

		gui.open(reference);
	}
}
