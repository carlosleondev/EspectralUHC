package io.github.carlosdiamon.gui.menu.team;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.gui.AbstractMenu;
import io.github.carlosdiamon.uhc.setting.TeamSetting;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.Collections;

@Singleton
public class TeamMenu
	extends AbstractMenu {

	@Inject private TeamSetting teamSetting;
	@Inject private ConfigHandler<TeamConfig> teamConfig;
	@Inject private TeamManager teamManager;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private MessageHandler messageHandler;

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
		defaultFiller(gui, Material.BLUE_STAINED_GLASS_PANE);
		gui.setItem(6, 5, createBackItem(player, previousMenu));

		gui.setItem(10, createOptionItem("size", teamSetting.teamSize()));
		gui.setItem(12, createOptionItem("friendly-fire", teamSetting.friendlyFire()));
		gui.setItem(28, createOptionItem("create", teamSetting.createTeam()));
		gui.setItem(30, createOptionItem("backpack", teamSetting.teamInventory()));
		gui.setItem(15, createItem("random", action -> {
			final var teamSize = teamSetting.teamSize().value();
			teamStorage.allTeamsMap().clear();
			final var players = new ArrayList<>(playerStorage.allPlayers());
			Collections.shuffle(players);
			for (int i = 0; i < players.size(); i += teamSize) {
				final var captain = players.get(i);
				final var team = teamManager.createEmptyTeam(
					teamConfig.get()
						.defaultTeamName()
						.replace("<player_name>", captain.username()),
					true
				);
				team.addPlayer(captain);
				for (int j = 1; j < teamSize && (i + j) < players.size(); j++) {
					team.addPlayer(players.get(i + j));
				}
			}
			messageHandler.send(action.getWhoClicked(), "team.shuffle", DecorationType.SUCCESS);
		}));

		gui.setItem(33, createItem("redvsblue", action -> {
			teamStorage.allTeamsMap()
				.clear();
			final var players = new ArrayList<>(playerStorage.allPlayers());
			Collections.shuffle(players);
			final var maxSize = players.size() / 2;

			final var conf = teamConfig.get();

			final var redTeam = teamManager.createEmptyTeam(conf.redTeam().name(), false);
			redTeam.icon(conf.redTeam().icon());
			redTeam.color(conf.redTeam().color());

			final var blueTeam = teamManager.createEmptyTeam(conf.blueTeam().name(), false);
			blueTeam.icon(conf.blueTeam().icon());
			blueTeam.color(conf.blueTeam().color());

			for (final var reference : players) {
				if (redTeam.members()
					    .size() < maxSize) {
					redTeam.addPlayer(reference);
				} else {
					blueTeam.addPlayer(reference);
				}
			}
			messageHandler.send(action.getWhoClicked(), "team.shuffle", DecorationType.SUCCESS);
		}));

		gui.open(player);
	}
}
