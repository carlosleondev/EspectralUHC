package io.github.carlosdiamon.espectraluhc.gui.menu.world;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.teleport.LocationService;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.teleport.service.EdgesLocationService;
import io.github.carlosdiamon.espectraluhc.teleport.service.ScatterLocationService;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.List;

@Singleton
public class WorldMenu extends AbstractMenu {

	private static final Component NOT_IMPLEMENTED = Component.text("No Implement", NamedTextColor.RED);
	@Inject private GameConfigurationData data;
	@Inject private ConfigHandler<UhcConfig> configHandler;
	private final List<LocationService> locationService;
	@Inject
	public WorldMenu(
		EdgesLocationService edgesLocationService,
		ScatterLocationService scatterLocationService
	) {
		super("world", "uhc.host");
		locationService = List.of(edgesLocationService, scatterLocationService);
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var gui = createGui(player);
		filler(gui, Material.GREEN_STAINED_GLASS_PANE);
		final var config = configHandler.get().world();
		gui.setItem(6, 5, createBackItem(player, previousMenu));
		createOptionItem(gui, 20, "size", config.borderSizes(), data.borderSize(), data::borderSize);
		gui.setItem(22, createItem("close", action -> action.getWhoClicked().sendMessage(NOT_IMPLEMENTED)));
		createOptionItem(gui, 24, "random-location", locationService, data.randomLocation(), data::randomLocation);
		gui.open(player);
	}
}
