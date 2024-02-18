package io.github.carlosdiamon.uhc.listener;

import io.github.carlosdiamon.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.rezero.ReviveService;
import io.github.carlosdiamon.espectraluhc.skin.SkinStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.event.DeathTeamEvent;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcManager;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameEndEvent;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameStartedEvent;
import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import io.github.carlosdiamon.scoreboard.ScoreboardManager;
import io.github.carlosdiamon.uhc.setting.ChapterSetting;
import io.github.carlosdiamon.uhc.setting.GameSetting;
import io.github.carlosdiamon.uhc.setting.TeamSetting;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.Objects;

import static org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result.KICK_WHITELIST;

@Singleton
public class UhcListener
	implements Listener {

	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private MessageHandler messageHandler;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage uhcTeamStorage;
	@Inject private ScoreboardManager scoreboardManager;
	@Inject private SkinStorage skinStorage;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private GameSetting gameSetting;
	@Inject private ChapterSetting chapterSetting;
	@Inject private TeamSetting teamSetting;
	@Inject private UhcManager uhcManager;
	@Inject private ReviveService reviveService;
	@Inject private Uhc uhc;


	@EventHandler
	public void scatterPlayers(final GameStartedEvent event) {
		final var sound = configHandler.get().uhc().scatterSound();

		final var kyoriSound = (sound != null) ? Sound.sound(sound.key(), Sound.Source.AMBIENT, 1f, 1f) : null;

		final var players = event.players();
		players.forEach(player -> {
			player.setGlowing(false);
			player.setInvulnerable(false);
			player.setWalkSpeed(0.2f);
			player.setGameMode(GameMode.SURVIVAL);
			if (sound != null) {
				player.playSound(kyoriSound);
			}
			player.setHealth(20);
			player.setHealthScale(20);
			scoreboardManager.addPlayer(player, Stage.UHC.name().toLowerCase());
			player.setFoodLevel(20);
			player.setSaturation(20);
		});
	}

	@EventHandler
	public void joinPlayer(final AsyncPlayerPreLoginEvent event) {
		final var player = Bukkit.getPlayerExact(event.getName());

		if (player == null
		    || player.isWhitelisted()
		    || player.hasPermission("uhc.spectator.bypass")
		) {
			return;
		}

		if (!gameSetting.spectatorEnabled()
			     .value()) {
			event.disallow(KICK_WHITELIST, messageHandler.replacing(player, "game.no-spectator"));
			return;
		}

		if (!gameSetting.spectatorMember()
			     .value() || !player.hasPermission("uhc.game.spectator")) {
			event.disallow(KICK_WHITELIST, messageHandler.replacing(player, "player.error.no-spectate"));
		}
	}

	@EventHandler
	public void endGame(final GameEndEvent event) {
		final var teamWinner = event.team();
		final var resolver = TagResolver.resolver(
			Placeholder.styling("team_color", teamWinner.color()),
			ComponentArgument.resolve(teamWinner),
			ComponentArgument.resolveObject(teamWinner.name())
		);

		messageHandler.send(
			Bukkit.getOnlinePlayers(),
			"end-broadcast",
			DecorationType.INFO,
			resolver
		);

		final var title = Title.title(
			messageHandler.replacing(null, "chapter.end-title"),
			Component.empty(), ComponentUtil.titleDuration(10, 10, 10)
		);

		pluginExecutor.runAsync(() -> Bukkit.getOnlinePlayers()
			                              .forEach(player -> player.showTitle(title))
		);

		Bukkit.getScheduler()
			.cancelTask(uhcManager.idTask());
		uhc.stage(Stage.LOBBY);
	}

	@EventHandler
	public void pvpPlayer(final EntityDamageByEntityEvent event) {
		if (!((event.getDamager() instanceof Player damager) &&
		      (event.getEntity() instanceof Player player))) {
			return;
		}

		if (uhc.currentChapter() < chapterSetting.pvpChapter().value()) {
			event.setCancelled(true);
			return;
		}

		final var uhcDamager = playerStorage.getPlayer(damager.getUniqueId());
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcDamager == null || uhcPlayer == null || (Objects.equals(
			uhcDamager.teamId(),
			uhcPlayer.teamId()) && !teamSetting.friendlyFire()
				                        .value())) {
			event.setDamage(0);
			event.setCancelled(true);
		}

	}

	@EventHandler
	public void deathPlayer(final PlayerDeathEvent event) {
		final var player = event.getPlayer();
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcPlayer == null) {
			return;
		}

		final var killer = player.getKiller();

		if (killer != null) {
			final var uhcKiller = playerStorage.getPlayer(killer.getUniqueId());
			if (uhcKiller == null) {
				return;
			}
			uhcKiller.incrementKill();
			final var teamKiller = uhcTeamStorage.getTeam(uhcKiller.teamId());
			if (teamKiller != null) {
				teamKiller.incrementKill();
			}
		}

		final var loc = player.getLocation();

		loc.getBlock()
			.setType(Material.NETHER_BRICK_FENCE);
		final var block = loc.getBlock()
			                  .getRelative(BlockFace.UP);
		block.setType(Material.PLAYER_HEAD);
		final var skull = (Skull) block.getState();
		skull.setOwnerProfile(skinStorage.getPlayerProfile(player));
		skull.update();

		loc.getBlock()
			.getRelative(BlockFace.DOWN)
			.setType(configHandler.get()
				         .uhc()
				         .deathBlocks()
				         .getDeathBlock()
				         .material());

		if (!uhcPlayer.isLife()) { // if they change the mode of a dead player
			return;
		}

		uhcPlayer.life(false);
		uhcPlayer.teamChat(false);
		player.setGameMode(GameMode.SPECTATOR);

		if (gameSetting.spectatorEnabled().value()) {
			pluginExecutor.runLater(() -> {
				if (gameSetting.spectatorMember().value()
				    && !player.hasPermission("uhc.game.spectator")
				) {
					player.kick(messageHandler.replacing(player, "player.no-spectator"));
					player.setWhitelisted(false);
				}
			}, 20 * 10L);
		} else {
			player.kick(messageHandler.replacing(player, "game.no-spectator"));
			player.setWhitelisted(!player.hasPermission("uhc.spectator.bypass"));
		}

		reviveService.addPlayer(uhcPlayer, loc);

		final var team = uhcTeamStorage.getTeam(uhcPlayer.teamId());

		if (team == null) {
			return;
		}

		if (team.members().stream().map(UhcPlayer::isLife).findAny().isEmpty()) {
			team.life(false);
			Bukkit.getPluginManager().callEvent(new DeathTeamEvent(team));
		}

	}

	@EventHandler
	public void deathTeam(final DeathTeamEvent event) {
		final var team = event.team();
		final var resolver = TagResolver.resolver(
			Placeholder.styling("team_color", team.color()),
			ComponentArgument.resolve(team),
			ComponentArgument.resolveObject(team.name())
		);
		messageHandler.send(
			Bukkit.getOnlinePlayers(),
			"team.death",
			DecorationType.INFO,
			resolver
		);
	}
}
