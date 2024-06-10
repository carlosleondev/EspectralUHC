package io.github.carlosdiamon.espectraluhc.uhc;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.concurrent.thread.CountDown;
import io.github.carlosdiamon.espectraluhc.concurrent.thread.GameThread;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.listener.ListenerManager;
import io.github.carlosdiamon.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.lobby.listener.LobbyListener;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.teleport.ScatterManager;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameEndEvent;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameStartedEvent;
import io.github.carlosdiamon.espectraluhc.uhc.listener.UhcListener;
import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import io.github.carlosdiamon.espectraluhc.world.WorldService;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

import java.util.ArrayList;
import java.util.Collection;

public class UhcManagerImpl
	implements UhcManager {

	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private ListenerManager listenerManager;
	@Inject private MessageHandler messageHandler;
	@Inject private LobbyListener lobbyListener;
	@Inject private UhcListener uhcListener;
	@Inject private GameThread gameThread;
	@Inject private GameService gameService;
	@Inject private WorldService worldService;
	@Inject private GameConfigurationData data;
	@Inject private ScatterManager scatterManager;
	@Inject private UhcWorld uhcWorld;
	@Inject private Lobby lobby;
	@Inject private Uhc uhc;

	private int taskId = -1;

	@Override
	public void startGame(@NotNull final Player reference) {
		if (taskId != -1) {
			messageHandler.send(reference, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		final var world = uhcWorld.world();

		if (world == null) {
			messageHandler.send(reference, "world.error.unloaded", DecorationType.ERROR,
			                    ComponentArgument.resolveObject(uhcWorld.name()));
			return;
		}

		final var config = configHandler.get();

		gameService.clearPlayersForScatter()
			.whenComplete((teams, throwable) -> {
				if (throwable != null) {
					throwable.printStackTrace();
					return;
				}
				if (teams.size() < config.minPlayers()) {
					messageHandler.send(reference, "game.error.no-players-min", DecorationType.ERROR,
					                    ComponentArgument.resolveObject(config.minPlayers()));
					return;
				}

				pluginExecutor.run(() -> gameService.getPlayerNoTeam().forEach(player -> {
					player.setGameMode(GameMode.SPECTATOR);
					if (!PermissionHelper.hasPermission(player, "player.spectator", "host")) {
						player.kick(messageHandler.replacing(player, "player.error.no-spectate"));
					}
				}));

				messageHandler.send(reference, "game.player-ready", DecorationType.INFO);
				prepareWorld(reference, world);
				scatterPlayers(reference, teams, world);
			});
	}

	private void scatterPlayers(
		@NotNull final Player reference,
		@NotNull final Collection<UhcTeam> teams,
		@NotNull final World world
	) {
		final var config = configHandler.get();
		final var effects = new ArrayList<PotionEffect>(2);

		if (config.scatterDarkness()) {
			effects.add(new PotionEffect(PotionEffectType.BLINDNESS, -1, 250, false, false, true));
		}

		effects.add(new PotionEffect(PotionEffectType.JUMP, -1, 250, false, false, true));

		pluginExecutor.run(() -> {
			final var service = data.randomLocation();
			final var size = (int) world.getWorldBorder().getSize() / 2;
			scatterManager.scatterTeam(teams, world, service, size - 5)
				.whenComplete((players, throwable) -> {
					if (throwable != null) {
						throwable.printStackTrace();
						return;
					}

					players.forEach(player -> {
						player.setGameMode(GameMode.SURVIVAL);
						player.addPotionEffects(effects);
						player.getInventory().clear();
						player.setGlowing(false);
						player.setFlying(false);
						player.setWalkSpeed(0f);
					});

					pluginExecutor.bukkitRunnableTimerAsync(new CountDown(), 0, 20L);
					messageHandler.send(reference, "game.start", DecorationType.SUCCESS,
					                    ComponentArgument.resolveObject(uhc.host()));

					taskId = pluginExecutor.bukkitRunnableTimer(gameThread, 20 * 10L, 20L);

					pluginExecutor.runLater(() -> {
						listenerManager.unload(lobbyListener);
						listenerManager.load(uhcListener);
						Bukkit.getPluginManager().callEvent(new GameStartedEvent(players));

						lobby.destroy(world);
					}, 20L * 10L);

					uhc.stage(Stage.UHC);
				});
		});

	}

	private void prepareWorld(
		@NotNull final Player player,
		@NotNull final World world
	) {
		pluginExecutor.run(() -> worldService.prepareWorld(data.borderSize()));

		pluginExecutor.run(() -> {
			worldService.cancelChunky(); // Cancel chunky task if running
			world.getEntities().stream()
				.filter(entity -> entity.getType() == EntityType.DROPPED_ITEM)
				.forEach(Entity::remove);
			messageHandler.send(player, "game.world-ready", DecorationType.INFO);
		});
	}

	@Override
	public void stopGame(@NotNull final Player reference) {
		if (taskId == -1) {
			messageHandler.send(reference, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		final var world = uhcWorld.world();

		if (world == null) {
			messageHandler.send(reference, "world.error.unloaded", DecorationType.ERROR,
			                    ComponentArgument.resolveObject(uhcWorld.name()));
			return;
		}

		Bukkit.getScheduler().cancelTask(taskId);
		lobby.build(world).whenComplete((location, throwable) -> {
			if (throwable != null) {
				throwable.printStackTrace();
				return;
			}

			Bukkit.getOnlinePlayers().forEach(pl -> TeleportUtil.teleportPlayer(pl, location));
		});

		listenerManager.load(lobbyListener);
		listenerManager.unload(uhcListener);

		uhc.currentChapterTime(0);
		uhc.currentChapter(0);

		Bukkit.getPluginManager().callEvent(new GameEndEvent());
		uhc.stage(Stage.LOBBY);

		taskId = -1;
		messageHandler.send(reference, "game.stop", DecorationType.SUCCESS);
	}
}