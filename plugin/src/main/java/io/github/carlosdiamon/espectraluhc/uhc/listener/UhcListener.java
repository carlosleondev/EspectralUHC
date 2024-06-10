package io.github.carlosdiamon.espectraluhc.uhc.listener;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreboardManager;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.event.DeathTeamEvent;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameEndEvent;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameStartedEvent;
import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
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
	@Inject private UhcTeamStorage teamStorage;
	@Inject private ScoreboardManager scoreboardManager;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private TeamConfigurationData teamConfigurationData;
	@Inject private Uhc uhc;

	private final List<UUID> ironPlayers;
	private UUID paperMan;

	public UhcListener(){
		this.ironPlayers = new ArrayList<>();
		paperMan = null;
	}

	@EventHandler
	public void gameStart(final GameStartedEvent event) {
		pluginExecutor.runLater(() -> {
			event.players()
				.forEach(player -> {
					player.setInvulnerable(false);
					player.setHealth(20);
					player.clearActivePotionEffects();
					player.setFoodLevel(20);
					player.setHealthScale(20);
					player.setExp(0);
					player.setWalkSpeed(0.2F);
					ironPlayers.add(player.getUniqueId());
					scoreboardManager.assignBoard(player, Stage.UHC.name().toLowerCase());
				});
		}, 5L);
		paperMan = null;
	}

	@EventHandler
	public void endGame(final GameEndEvent event) {
		final var winner = event.winner();

		String key;
		TagResolver resolver;

		if (winner != null) {
			key = "end";
			resolver = TagResolver.resolver(
				ComponentArgument.resolveObject(winner.name()),
				ComponentArgument.resolve(winner),
				Placeholder.styling("team_color", winner.color().kyori())
			);
		} else {
			key = "draw";
			resolver = TagResolver.empty();
		}

		final var players = Bukkit.getOnlinePlayers();

		final var title = ComponentUtil.title(
			messageHandler.replacing(null, "chapter.%s-title".formatted(key), resolver),
			3, 10, 5
		);

		messageHandler.send(players, "chapter.%s-broadcast".formatted(key), DecorationType.INFO, resolver);
		pluginExecutor.runAsync(() -> players.forEach(player -> player.showTitle(title)));

		ironPlayers.clear();
	}

	@EventHandler
	public void deathTeam(final DeathTeamEvent event) {
		final var team = event.team();
		final var resolver = TagResolver.resolver(
			Placeholder.styling("team_color", team.color().kyori()),
			ComponentArgument.resolve(team),
			ComponentArgument.resolveObject(team.name())
		);
		messageHandler.send(Bukkit.getOnlinePlayers(), "team.death", DecorationType.INFO, resolver);
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void playerCombatLog(final EntityDamageByEntityEvent event) {
		if (!(event.getEntity() instanceof Player player
		      && event.getDamager() instanceof Player damager)
		) {
			return;
		}

		if (uhc.currentChapter() < uhc.pvpChapter()) {
			event.setCancelled(true);
			damager.sendActionBar(messageHandler.replacing(damager, "chapter.error.break-pact"));
			return;
		}

		if (teamConfigurationData.friendlyFire()) {
			return;
		}

		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());
		final var uhcDamager = playerStorage.getPlayer(damager.getUniqueId());

		if (uhcDamager != null && uhcPlayer != null &&
		    Objects.equals(uhcDamager.teamId(), uhcPlayer.teamId())
		) {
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

		if (player.isBlocking()) {
			return;
		}

		if (paperMan == null) {
			paperMan = player.getUniqueId();
			final var resolver = listResolver(player);

			messageHandler.send(Bukkit.getOnlinePlayers(), "game.paper-man", DecorationType.INFO, resolver);
		}

		ironPlayers.remove(player.getUniqueId());
		if (ironPlayers.size() == 1) {
			final var ironPlayer = Bukkit.getOfflinePlayer(ironPlayers.get(0));
			final var resolver = listResolver(ironPlayer);
			messageHandler.send(Bukkit.getOnlinePlayers(), "game.iron-man", DecorationType.INFO, resolver);
			ironPlayers.clear();
		}
	}

	private TagResolver listResolver(@NotNull final OfflinePlayer player) {
		final var builder = TagResolver.builder();
		builder.resolver(ComponentArgument.resolveObject(player.getName()));

		final var reference = playerStorage.getPlayer(player.getUniqueId());

		if (reference == null) { // wtf
			return builder.build();
		}

		builder.resolver(ComponentArgument.resolve(reference));

		final var team = teamStorage.getTeam(reference.teamId());

		if (team != null) {
			builder.resolver(ComponentArgument.resolve(team));
			builder.resolver(Placeholder.styling("team_color", team.color().kyori()));
		}
		return builder.build();
	}
}
