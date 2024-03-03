package io.github.carlosdiamon.espectraluhc.gui.menu.team;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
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
		super("team", "uhc.host");
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var gui = createGui(player);
		final var config = configHandler.get();
		filler(gui, Material.BLUE_STAINED_GLASS_PANE);
		gui.setItem(6, 5, createBackItem(player, previousMenu));

		createOptionItem(gui, 10, "size", config.setting().sizes(), data.teamSize(), data::teamSize);
		createBooleanItem(gui, 12, "friendly-fire", data.friendlyFire(), data::friendlyFire);
		createBooleanItem(gui, 28, "create", data.createTeam(), data::createTeam);
		createBooleanItem(gui, 30, "backpack", data.teamInventory(), data::teamInventory);
		gui.setItem(15, createItem("random", action -> teamService.generateTeamRandom((Player) action.getWhoClicked())));
		gui.setItem(33, createItem("redvsblue", action -> teamService.generateTeamRedVsBlue((Player) action.getWhoClicked())));

		gui.open(player);
	}
}
