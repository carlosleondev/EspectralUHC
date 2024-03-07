package io.github.carlosdiamon.espectraluhc.uhc;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.concurrent.thread.CountDown;
import io.github.carlosdiamon.espectraluhc.concurrent.thread.GameThread;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.teleport.ScatterManager;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameDrawEvent;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameStartedEvent;
import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.espectraluhc.listener.ListenerManager;
import io.github.carlosdiamon.espectraluhc.lobby.listener.LobbyListener;
import io.github.carlosdiamon.espectraluhc.uhc.listener.UhcListener;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class UhcManagerImpl
	implements UhcManager {

	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private ListenerManager listenerManager;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private GameThread gameThread;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private ScatterManager scatterManager;
	@Inject private MessageHandler messageHandler;
	@Inject private LobbyListener lobbyListener;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private UhcListener uhcListener;
	@Inject private GameConfigurationData gameConfigurationData;
	@Inject private UhcWorld uhcWorld;
	@Inject private Lobby lobby;
	@Inject private Uhc uhc;

	@Override
	public void uhcStart(final @NotNull Player player) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(
				player,
				"game.error.active-game",
				DecorationType.ERROR
			);
			return;
		}

		final var config = configHandler.get();
		final var minPlayers = config.world().minPlayers();

		if (teamStorage.teams().size() < minPlayers) {
			messageHandler.send(
				player,
				"game.error.no-players-min",
				DecorationType.ERROR,
				ComponentArgument.resolveObject(minPlayers)
			);
			return;
		}

		final var world = uhcWorld.world();

		if (world == null) {
			messageHandler.send(
				player,
				"world.error.unloaded",
				DecorationType.ERROR,
				ComponentArgument.resolveObject(uhcWorld.name())
			);
			return;
		}

		pluginExecutor.run(
			() -> uhcWorld.worldsNotIgnored()
				      .forEach(w -> {
								w.setDifficulty(config.world().worldDifficulty());
								w.getWorldBorder().setSize(gameConfigurationData.borderSize());
								w.setGameRule(GameRule.NATURAL_REGENERATION, false);
								w.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
								w.setGameRule(GameRule.DO_WEATHER_CYCLE, true);
								w.setGameRule(GameRule.DO_MOB_SPAWNING, true);
								w.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
								w.setTime(0);
								w.setPVP(true);
							})
		);

		pluginExecutor.run(() -> world.getEntities()
			                              .stream()
			                              .filter(entity -> entity.getType()
			                                                == EntityType.DROPPED_ITEM)
			                              .forEach(Entity::remove)
		);

		messageHandler.send(player, "game.world-ready", DecorationType.INFO);
		listenerManager.unload(lobbyListener);
		listenerManager.load(uhcListener);

		pluginExecutor.runAsync(() -> {
			final var spectatorMember = gameConfigurationData.spectatorEnabled();

			for (final var reference : playerStorage.players()) {
				final var playerReference = reference.player();
				if (playerReference == null || !playerReference.isOnline()) {
					playerStorage.removePlayer(reference.uniqueId());
					continue;
				}

				final var team = teamStorage.getTeam(reference.teamId());

				if (team != null) {
					continue;
				}

				playerReference.setGameMode(GameMode.SPECTATOR);
				reference.life(false);

				if (!((PermissionHelper.hasPermission(playerReference, "player.spectator") && spectatorMember)
				      && PermissionHelper.hasPermission(playerReference, "host"))) {
					playerReference.kick(messageHandler.replacing(playerReference, "player.error.no-spectate"));
				}
			}

			messageHandler.send(player, "game.player-ready", DecorationType.INFO);
			scatterPlayers(player, world);
		});
	}

	private void scatterPlayers(@NotNull final Player player, @NotNull final World world) {
		pluginExecutor.run(() -> {
			final var locationService = gameConfigurationData.randomLocation();
			final var border = (int) world.getWorldBorder().getSize() / 2;
			final var teams = teamStorage.teams();
			for (final var team : teams) {
				team.members()
					.forEach(member -> {
						final var memberPlayer = member.player();
						if (memberPlayer != null) {
							memberPlayer.setGameMode(GameMode.SURVIVAL);
							memberPlayer.getInventory().clear();
							memberPlayer.getActivePotionEffects().clear();
							memberPlayer.setWalkSpeed(0F);
							memberPlayer.setInvulnerable(true);
							memberPlayer.setAllowFlight(false);
							memberPlayer.setGlowing(false);
							memberPlayer.setFlying(false);
							memberPlayer.getPassengers().clear();
						}
					});
			}

			scatterManager.scatterTeam(teams, world, locationService, border - 5)
				.whenComplete(
					(players, throwable) -> {
						messageHandler.send(player, "game.locations-ready", DecorationType.INFO,
						                    ComponentArgument.resolveObject(players.size()));

						pluginExecutor.bukkitRunnableTimerAsync(new CountDown(), 0, 20L);

						messageHandler.send(player, "game.start", DecorationType.SUCCESS,
							ComponentArgument.resolveObject(player.name()));

						final var taskId = pluginExecutor.bukkitRunnableTimer(gameThread, 20 * 10L, 20L);
						uhc.taskId(taskId);
						pluginExecutor.runLater(() -> {
							Bukkit.getPluginManager().callEvent(new GameStartedEvent(players));
							lobby.destroy(world);
						}, 20L * 10L);

					});
		});
		uhc.stage(Stage.UHC);
	}

	@Override
	public void uhcStop(@NotNull final Player player) {
		if (uhc.stage() != Stage.UHC) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		Bukkit.getScheduler().cancelTask(uhc.taskId());
		messageHandler.send(player, "game.stop", DecorationType.SUCCESS);
		listenerManager.load(lobbyListener);
		listenerManager.unload(uhcListener);

		lobby.build(uhcWorld.world());

		uhc.currentChapterTime(0);
		uhc.currentChapter(0);

		Bukkit.getPluginManager().callEvent(new GameDrawEvent(null));
		uhc.stage(Stage.LOBBY);


		final var location = lobby.spawnLocation();

		if (location != null) {
			pluginExecutor.run(() -> Bukkit.getOnlinePlayers().forEach(pl -> TeleportUtil.teleportPlayer(pl, location)));
		}

	}
}
