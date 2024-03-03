package io.github.carlosdiamon.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.Collections;

@Singleton
public class TeamService {

	@Inject private TeamManager teamManager;
	@Inject private ConfigHandler<TeamConfig> configHandler;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private MessageHandler messageHandler;
	@Inject private TeamConfigurationData data;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private Uhc uhc;

	public void generateTeamRandom(@NotNull final Player player) {
		if (!PermissionHelper.hasPermission(player, "uhc.host")) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		pluginExecutor.run(() -> {
			teamStorage.removeAll();
			final var players = new ArrayList<>(playerStorage.players());
			Collections.shuffle(players);

			final var teamSize = data.teamSize();

			for (int i = 0; i < players.size(); i += teamSize) {
				final var captain = players.get(i);
				final var team = teamManager.createDefaultTeam(captain, player);

				if (team != null) {
					for (int j = i + 1; j < i + teamSize && j < players.size(); j++) {
						team.addPlayer(players.get(j));
					}
				} else {
					messageHandler.send(player, "team.error.create", DecorationType.ERROR);
				}
			}

			messageHandler.send(player, "team.shuffle", DecorationType.SUCCESS, ComponentArgument.resolveObject(teamStorage.teams().size()));
		});
	}

	public void generateTeamRedVsBlue(@NotNull final Player player) {
		if (!PermissionHelper.hasPermission(player, "uhc.host")) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		pluginExecutor.run(() -> {
			teamStorage.removeAll();
			final var players = new ArrayList<>(playerStorage.players());
			Collections.shuffle(players);
			final var maxSize = players.size() / 2;

			final var config = configHandler.get();

			final var teamRed = teamManager.createRiggedTeam(
				config.redTeam().name(),
				config.redTeam().color(),
				config.redTeam().icon(),
				true
			);

			final var blue = teamManager.createRiggedTeam(
				config.blueTeam().name(),
				config.blueTeam().color(),
				config.blueTeam().icon(),
				true
			);

			if (teamRed == null || blue == null) {
				messageHandler.send(player, "team.error.create", DecorationType.ERROR);
				return;
			}

			for (int i = 0; i < players.size(); i++) {
				if (i < maxSize) {
					teamRed.addPlayer(players.get(i));
				} else {
					blue.addPlayer(players.get(i));
				}
			}

			messageHandler.send(player, "team.shuffle", DecorationType.SUCCESS);
		});
	}

}
