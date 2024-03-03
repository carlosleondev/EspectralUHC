package io.github.carlosdiamon.espectraluhc.player.listener;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.event.UhcPlayerDeathEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.espectraluhc.rezero.ReviveService;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.event.DeathTeamEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.skin.PlayerHeadProvider;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class PlayerListener implements Listener {

	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private PlayerHeadProvider headProvider;
	@Inject private MessageHandler messageHandler;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private ReviveService reviveService;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private GameConfigurationData setting;
	@Inject private Uhc uhc;

	@EventHandler
	public void playerDeath(final UhcPlayerDeathEvent event) {
		if (uhc.stage() == Stage.LOBBY) {
			System.out.println("HACERLO EN LOBBY?");
			return;
		}

		final var player = event.player();
		final var uhcPlayer = event.uhcPlayer();

		if (!uhcPlayer.isLife()) {
			System.out.println("No BRO, no cumples con la condicion de estar vivo !!!!!!");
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

		final var sound = uhcPlayer.sound();

		if (sound != null) {
			pluginExecutor.runAsync(() -> {
				Bukkit.getOnlinePlayers().forEach(reference -> reference.playSound(
					sound,
					player.getLocation().getBlockX(),
					player.getLocation().getBlockY(),
					player.getLocation().getBlockZ()
				));
			});
		}

		uhcPlayer.life(false);

		final var team = teamStorage.getTeam(uhcPlayer.teamId());
		if (team != null) {
			final var alivePlayers = team.members().stream().filter(UhcPlayer::isLife).toList();
			if (alivePlayers.size() == 0) {
				team.life(false);
				uhc.decrementAliveTeams();
				Bukkit.getPluginManager().callEvent(new DeathTeamEvent(team));
			}
		}

		final var location = player.getLocation();
		reviveService.addPlayer(player, uhcPlayer, location);
		uhcPlayer.teamChat(false);
		player.setGameMode(GameMode.SPECTATOR);
		deathStructure(player, location);

		if (!setting.spectatorEnabled()) {
			player.kick(messageHandler.replacing(player, "player.error.no-spectate"));
			return;
		}

		pluginExecutor.runLater(() -> {
			if (!PermissionHelper.hasPermission(player, "player.spectator", "host")) {
				player.kick(messageHandler.replacing(player, "player.error.no-spectate"));
			}
		}, 20 * 10L);

	}

	private void deathStructure(@NotNull final Player player, @NotNull final Location location) {
		final var deathBlocks = configHandler.get().uhc().deathBlocks();
		location.getBlock().setType(Material.NETHER_BRICK_FENCE);
		headProvider.setBlockHead(player, location.getBlock().getRelative(BlockFace.UP));
		location.getBlock()
			.getRelative(BlockFace.DOWN)
			.setType(deathBlocks.getDeathBlock().material());
	}
}