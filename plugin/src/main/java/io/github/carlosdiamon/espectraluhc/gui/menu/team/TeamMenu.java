package io.github.carlosdiamon.espectraluhc.gui.menu.team;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import io.github.carlosdiamon.espectraluhc.team.TeamService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;


@Singleton
public class TeamMenu
	extends AbstractMenu {

	@Inject private TeamConfigurationData data;
	@Inject private ConfigHandler<TeamConfig> configHandler;
	@Inject private TeamService teamService;

	public TeamMenu() {
		super("team");
	}

	@Override
	public void openInventory(final @NotNull Player reference, final @Nullable BaseGui previousMenu) {
		final var gui = menuProvider.createMenu(this);
		menuProvider.menuFiller(gui, previousMenu, Material.BLUE_STAINED_GLASS_PANE);

		final var config = configHandler.get();
		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);

		gui.setItem(11, itemProvider.collectionBuilder("size", config.setting().sizes(), data.teamSize())
			                .action(data::teamSize)
			                .build()
		);

		gui.updateItem(13, itemProvider.toggleBuilder("friendly-fire", data.friendlyFire())
			                .action(data::friendlyFire)
			                .build()
		);

		gui.updateItem(15, itemProvider.toggleBuilder("create", data.friendlyFire())
			                .action(data::createTeam)
			                .build()
		);

		gui.setItem(30, itemProvider.createGuiItem("random", action -> teamService.generateTeamRandom(reference)));
		gui.setItem(32, itemProvider.createGuiItem("redvsblue", action -> teamService.generateTeamRedVsBlue(reference)));

		gui.open(reference);
	}
}
