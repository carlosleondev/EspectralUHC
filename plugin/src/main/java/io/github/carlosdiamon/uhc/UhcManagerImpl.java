package io.github.carlosdiamon.uhc;

import io.github.carlosdiamon.chapter.ChapterManager;
import io.github.carlosdiamon.concurrent.PluginExecutor;
import io.github.carlosdiamon.concurrent.thread.CountDown;
import io.github.carlosdiamon.concurrent.thread.GameThread;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.teleport.ScatterManager;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcManager;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameStartedEvent;
import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.listener.ListenerManager;
import io.github.carlosdiamon.listener.PlayerDamage;
import io.github.carlosdiamon.lobby.listener.LobbyListener;
import io.github.carlosdiamon.uhc.listener.UhcListener;
import io.github.carlosdiamon.uhc.setting.GameSetting;
import io.github.carlosdiamon.world.UhcWorld;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

@SuppressWarnings("unused")
public class UhcManagerImpl
	implements UhcManager {

	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private ChapterManager chapterManager;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private MessageHandler messageHandler;
	@Inject private GameSetting gameSetting;
	@Inject private ScatterManager scatterManager;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private UhcWorld uhcWorld;
	@Inject private Lobby lobby;
	@Inject private Uhc uhc;
	@Inject private UhcListener uhcListener;
	@Inject private LobbyListener lobbyListener;
	@Inject private ListenerManager listenerManager;
	@Inject private PlayerDamage playerDamage;
	private int idTask;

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

		final var onlinePlayers = Bukkit.getOnlinePlayers();

		final var minPlayers = config.world().minPlayers();

		if (onlinePlayers.size() < minPlayers) {
			messageHandler.send(
				player,
				"game.error.no-players-min",
				DecorationType.ERROR,
				ComponentArgument.resolveObject(minPlayers)
			);
			return;
		}

		messageHandler.send(player, "game.start", DecorationType.SUCCESS, ComponentArgument.resolveObject(player.name()));

		if (configHandler.get().uhc().basicStatsListener()) {
			listenerManager.load(playerDamage);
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

		pluginExecutor.run(() -> {
			for (final var wd : uhcWorld.worldsNotIgnored()) {
				wd.setDifficulty(config.world().worldDifficulty());
				wd.getWorldBorder().setSize(gameSetting.borderSize().value());
				wd.setGameRule(GameRule.NATURAL_REGENERATION, false);
				wd.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
				wd.setGameRule(GameRule.DO_WEATHER_CYCLE, true);
				wd.setGameRule(GameRule.DO_MOB_SPAWNING, true);
				wd.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
				wd.setTime(0);
				wd.setPVP(true);
			}
		});

		messageHandler.send(player, "game.world-ready", DecorationType.INFO);
		listenerManager.unload(lobbyListener);
		listenerManager.load(uhcListener);

		pluginExecutor.runLaterAsync(() -> {
			for (final var ref : playerStorage.allPlayers()) {
				final var refPlayer = ref.player();
				final var team = ref.hasTeam() ?
				                 teamStorage.getTeam(ref.teamId()) :
				                 null;
				if (refPlayer == null || !refPlayer.isOnline()) {
					playerStorage.deletePlayer(ref);
					validateTeam(ref, team, true);
					continue;
				}

				final var passengers = refPlayer.getPassengers();
				if (!passengers.isEmpty()) {
					passengers.forEach(refPlayer::removePassenger);
				}

				if (refPlayer.getGameMode() == GameMode.SPECTATOR) {
					validateTeam(ref, team, false);
					ref.life(false);
				}
			}
			messageHandler.send(player, "game.player-ready", DecorationType.INFO);
			scatterPlayers(player, world);
		}, 20L);


		uhc.stage(Stage.UHC);
	}

	private void validateTeam(@Nullable final UhcPlayer player, @Nullable final UhcTeam team, boolean delete) {
		if (player == null || team == null || team.lifePlayers().size() > 0) {
			return;
		}
		team.life(false);
		if (delete) {
			teamStorage.deleteTeam(team);
		}
	}

	private void scatterPlayers(@NotNull final Player player, @NotNull final World world) {
		scatterManager.scatterTeam(
				teamStorage.allTeams(),
				world,
				gameSetting.randomLocation()
					.value(),
				((int)world.getWorldBorder()
					      .getSize() / 2) - 20
			)
			.whenComplete((players, throwable) -> pluginExecutor.runLater(() -> {
				messageHandler.send(player, "game.locations-ready",
				                    DecorationType.INFO,
				                    ComponentArgument.resolveObject(players.size())
				);
				players.forEach(pl -> {
					pl.setGlowing(false);
					pl.setFlying(false);
					pl.setInvulnerable(true);
					pl.setGameMode(GameMode.SURVIVAL);
					pl.getInventory().clear();
					pl.setWalkSpeed(0);
				});
				lobby.destroy(world);
				pluginExecutor.bukkitRunnableTimerAsync(new CountDown(), 0, 20L);
				// :V
				idTask = pluginExecutor.timer(new GameThread(uhc, chapterManager, teamStorage), 20 * 5L, 20L);
				pluginExecutor.runLater(() -> Bukkit.getPluginManager().callEvent(new GameStartedEvent(players)), 20L * 5L);
			}, 20 * 5L));

	}

	@Override
	public void uhcStop(@NotNull final Player player) {
		if (uhc.stage() != Stage.UHC) {
			messageHandler.send(
				player,
				"game.error.game-inactive",
				DecorationType.ERROR
			);
			return;
		}

		Bukkit.getScheduler().cancelTask(idTask);
		messageHandler.send(player, "game.stop", DecorationType.SUCCESS);
		listenerManager.load(lobbyListener);
		listenerManager.unload(uhcListener);

		lobby.build(uhcWorld.world());

		uhc.currentChapterTime(0);
		uhc.currentChapterTime(0);

		final var location = lobby.spawnLocation();
		if (location != null) {
			Bukkit.getOnlinePlayers()
				.forEach(pl -> TeleportUtil.teleportPlayer(pl, location));
		}
		uhc.stage(Stage.LOBBY);
	}

	@Override
	public void idTask(final int idTask) {
		this.idTask = idTask;
	}

	@Override
	public int idTask() {
		return idTask;
	}
}
