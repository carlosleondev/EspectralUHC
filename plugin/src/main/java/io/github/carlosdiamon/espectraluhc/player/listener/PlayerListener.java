package io.github.carlosdiamon.espectraluhc.player.listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.blacklist.BlackListedManager;
import io.github.carlosdiamon.espectraluhc.player.event.UhcPlayerDeathEvent;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.rezero.ReviveService;
import io.github.carlosdiamon.espectraluhc.skin.handler.PlayerProfileHandler;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.uhc.GameService;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class PlayerListener implements Listener {

	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private PlayerProfileHandler profileHandler;
	@Inject private MessageHandler messageHandler;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private ReviveService reviveService;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private BlackListedManager blackListedManager;
	@Inject private GameService gameService;
	@Inject private Uhc uhc;

	@EventHandler
	public void playerDeath(final UhcPlayerDeathEvent event) {
		if (uhc.stage() == Stage.LOBBY) {
			return;
		}

		final var offlinePlayer = event.player();
		final var uhcPlayer = event.uhcPlayer();

		if (!uhcPlayer.isLife()) {
			return;
		}

		final var killer = event.uhcDamager();

		if (killer != null) {
			killer.incrementKill();
			final var team = teamStorage.getTeam(killer.teamId());
			if (team != null) {
				team.incrementKill();
			}
		}

		final var soundKey = uhcPlayer.soundKey();
		final var location = offlinePlayer.getLocation();

		if (location != null) {
			deathStructure(uhcPlayer, location);
			if (soundKey != null) {
				pluginExecutor.runAsync(() ->
					                        Bukkit.getOnlinePlayers().forEach(reference -> reference.playSound(
						                        Sound.sound(soundKey, Sound.Source.AMBIENT, 100, 1),
						                        location.getBlockX(),
						                        location.getBlockY(),
						                        location.getBlockZ()
					                        )));
			}
		}

		gameService.verifyDeadPlayer(uhcPlayer, false);

		uhcPlayer.channel("spectator");
		final var player = uhcPlayer.player();
		if (player == null) { // offline
			messageHandler.send(Bukkit.getOnlinePlayers(), "game.disconnect-death", DecorationType.INFO, ComponentArgument.resolveObject(offlinePlayer.getName()));
			return;
		}

		if (location != null) { // lazy
			reviveService.addPlayer(uhcPlayer, player, location);
		}

		player.setGameMode(GameMode.SPECTATOR);
		pluginExecutor.runLater(() -> {
			if (blackListedManager.contains(offlinePlayer.getName())) {
				player.kick(messageHandler.replacing(player, "player.error.blacklisted"));
			} else if (!PermissionHelper.hasPermission(player, "player.spectator", "host")) {
				player.kick(messageHandler.replacing(player, "player.error.no-spectate"));
			}
		}, 20 * 10L);
	}

	private void deathStructure(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Location location
	) {
		final var deathBlocks = configHandler.get().deathBlocks();
		location.getBlock().setType(Material.NETHER_BRICK_FENCE);
		final var block = location.getBlock().getRelative(BlockFace.UP);
		profileHandler.getPlayerProfile(uhcPlayer.uniqueId(), uhcPlayer.username())
			.thenAccept(profile -> setBlockHead(profile, block));

		location.getBlock()
			.getRelative(BlockFace.DOWN)
			.setType(deathBlocks.getDeathBlock().material());
	}

	public void setBlockHead(
		@NotNull final PlayerProfile profile,
		@NotNull final Block block
	) {
		block.setType(Material.PLAYER_HEAD);
		final var skull = (Skull) block.getState();
		skull.setPlayerProfile(profile);
		skull.update();
	}

}