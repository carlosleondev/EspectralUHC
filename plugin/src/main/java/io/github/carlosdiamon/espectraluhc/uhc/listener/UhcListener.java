package io.github.carlosdiamon.espectraluhc.uhc.listener;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event.GameDrawEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.event.DeathTeamEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event.GameEndEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event.GameStartedEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.ComponentUtil;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.listener.ListenerManager;
import io.github.carlosdiamon.espectraluhc.lobby.listener.LobbyListener;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreboardManager;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Singleton
public class UhcListener
	implements Listener {

	@Inject private MessageHandler messageHandler;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private ScoreboardManager scoreboardManager;
	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private TeamConfigurationData teamConfigurationData;
	@Inject private Uhc uhc;

	@Inject private LobbyListener lobbyListener;
	@Inject private UhcListener uhcListener;
	@Inject private ListenerManager listenerManager;

	private final List<UUID> ironPlayers;

	public UhcListener(){
		this.ironPlayers = new ArrayList<>();
	}

	@EventHandler
	public void gameStart(final GameStartedEvent event) {
		final var bukkitSound = configHandler.get()
			                        .uhc()
			                        .scatterSound();
		final var sound = PluginUtil.parseSound(bukkitSound.key(), 1, 1);
		pluginExecutor.runLater(() -> event.players()
			                              .forEach(player -> {
				                              player.setInvulnerable(false);
				                              player.setHealth(20);
				                              player.setFoodLevel(20);
				                              player.setHealthScale(20);
																			player.setExp(0);
				                              player.playSound(sound);
				                              player.setWalkSpeed(0.2F);
																			ironPlayers.add(player.getUniqueId());
				                              scoreboardManager.addPlayer(player, Stage.UHC.name().toLowerCase());
																		}), 5L
		);
	}

	@EventHandler
	public void endGame(final GameEndEvent event) {
		final var teamWinner = event.team();
		uhc.stage(Stage.END);
		if (teamWinner != null) {
			final var resolver = TagResolver.resolver(
				Placeholder.styling("team_color", teamWinner.colorKyori()),
				ComponentArgument.resolve(teamWinner),
				ComponentArgument.resolveObject(teamWinner.name())
			);

			messageHandler.send(
				Bukkit.getOnlinePlayers(),
				"chapter.end-broadcast",
				DecorationType.INFO,
				resolver
			);

			final var title = Title.title(
				messageHandler.replacing(null, "chapter.end-title", resolver),
				Component.empty(), ComponentUtil.titleDuration(1, 10, 3)
			);

			pluginExecutor.runAsync(() -> Bukkit.getOnlinePlayers()
				                              .forEach(player -> {
																				player.showTitle(title);
																				scoreboardManager.addPlayer(player, Stage.END.name().toLowerCase());
				                              })
			);
		}
		listenerManager.unload(uhcListener);
		listenerManager.load(lobbyListener);
		ironPlayers.clear();
	}

	@EventHandler
	public void drawGame(final GameDrawEvent event) {
		final var teams = event.getWinners();
		final var title = Title.title(
			messageHandler.replacing(null, "chapter.draw-title"),
			Component.empty(), ComponentUtil.titleDuration(1, 10, 3)
		);
		pluginExecutor.runAsync(() -> Bukkit.getOnlinePlayers().forEach(player -> {
			player.showTitle(title);
			scoreboardManager.addPlayer(player, Stage.END.name().toLowerCase());
		}));
		final var resolver = ComponentArgument.resolveObject(teams);
		listenerManager.unload(uhcListener);
		listenerManager.load(lobbyListener);

		ironPlayers.clear();
		messageHandler.send(Bukkit.getOnlinePlayers(), "chapter.draw-broadcast", DecorationType.INFO, resolver);
	}

	@EventHandler
	public void deathTeam(final DeathTeamEvent event) {
		final var team = event.team();
		final var resolver = TagResolver.resolver(
			Placeholder.styling("team_color", team.colorKyori()),
			ComponentArgument.resolve(team),
			ComponentArgument.resolveObject(team.name())
		);
		messageHandler.send(Bukkit.getOnlinePlayers(), "team.death", DecorationType.INFO, resolver);
	}

	@EventHandler
	public void playerCombatLog(final EntityDamageByEntityEvent event) {
		if (!(event.getEntity() instanceof Player player && event.getDamager() instanceof Player damager)) {
			return;
		}

		if (uhc.currentChapter() < uhc.pvpChapter()) {
			event.setCancelled(true);
			return;
		}

		final var uhcDamager = playerStorage.getPlayer(player.getUniqueId());
		final var uhcPlayer = playerStorage.getPlayer(damager.getUniqueId());

		if (uhcDamager == null || uhcPlayer == null
		    || (Objects.equals(uhcDamager.teamId(), uhcPlayer.teamId())
		        && !teamConfigurationData.friendlyFire())) {
			event.setCancelled(true);
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void playerDamageEvent(final EntityDamageEvent event) {
		if (ironPlayers.isEmpty() || event.isCancelled()) {
			return;
		}

		if (!(event.getEntity() instanceof Player player)) {
			return;
		}

		ironPlayers.remove(player.getUniqueId());
		if (ironPlayers.size() == 1) {
			final var ironPlayer = Bukkit.getPlayer(ironPlayers.get(0));
			if (ironPlayer != null) {
				messageHandler.send(Bukkit.getOnlinePlayers(), "game.iron-man", DecorationType.INFO, ComponentArgument.resolveObject(ironPlayer.name()));
			}
			ironPlayers.clear();
		}
	}
}
