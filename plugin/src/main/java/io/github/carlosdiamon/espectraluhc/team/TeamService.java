package io.github.carlosdiamon.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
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

	public void deleteAllTeams(@NotNull final Player player) {
		if (uhc.stage() == Stage.UHC) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		clearTeams();
		messageHandler.send(player, "team.delete-all", DecorationType.SUCCESS);
	}

	private void clearTeams() {
		playerStorage.players().forEach(uhcPlayer -> uhcPlayer.teamId(null));
		teamStorage.removeAll();
		uhc.aliveTeams(0);
	}

	public void generateTeamRandom(@NotNull final Player player) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		pluginExecutor.run(() -> {
			clearTeams();
			final var players = new ArrayList<>(playerStorage.players());
			Collections.shuffle(players);

			final var teamSize = data.teamSize();

			for (int i = 0; i < players.size(); i += teamSize) {
				final var captain = players.get(i);
				final var team = teamManager.createDefaultTeam(captain, player);

				if (team != null) {
					for (int j = i + 1; j < i + teamSize && j < players.size(); j++) {
						team.addMember(players.get(j));
					}
				} else {
					messageHandler.send(player, "team.error.create", DecorationType.ERROR);
				}
			}

			messageHandler.send(player, "team.shuffle", DecorationType.SUCCESS, ComponentArgument.resolveObject(teamStorage.teams().size()));
		});
	}

	public void generateTeamRedVsBlue(@NotNull final Player player) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		pluginExecutor.run(() -> {
			clearTeams();
			final var players = new ArrayList<>(playerStorage.players());
			Collections.shuffle(players);
			final var maxSize = players.size() / 2;

			final var config = configHandler.get().creator();

			final var readCreator = config.redTeam();
			final var blueCreator = config.blueTeam();

			final var teamRed = teamManager.createRiggedTeam(
				readCreator.name(),
				readCreator.color(),
				readCreator.icon(),
				true
			);

			final var blue = teamManager.createRiggedTeam(
				blueCreator.name(),
				blueCreator.color(),
				blueCreator.icon(),
				true
			);

			if (teamRed == null || blue == null) {
				messageHandler.send(player, "team.error.create", DecorationType.ERROR);
				return;
			}

			for (int i = 0; i < players.size(); i++) {
				if (i < maxSize) {
					teamRed.addMember(players.get(i));
				} else {
					blue.addMember(players.get(i));
				}
			}

			messageHandler.send(player, "team.shuffle", DecorationType.SUCCESS);
		});
	}

	public void openInventory(
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() == Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(team.name());

		if (!data.teamInventory()) {
			messageHandler.send(player, "team.error.inventory", DecorationType.INFO, resolver);
			return;
		}

		if (!team.contains(player.getUniqueId())) {
			messageHandler.send(player, "team.error.no-same-team", DecorationType.ERROR, resolver);
			return;
		}

		final var inventory = team.inventory();

		player.openInventory(inventory);
	}

}
