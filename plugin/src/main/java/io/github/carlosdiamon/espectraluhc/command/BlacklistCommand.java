package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.gui.menu.player.blacklisted.BlackListedMenu;
import io.github.carlosdiamon.espectraluhc.player.PlayerService;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.annotation.Command;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.inject.Inject;

@Command(names = { "bl", "blacklist"}, permission = "espectral.blacklist")
public class BlacklistCommand implements CommandClass {

	@Inject private PlayerService playerService;
	@Inject private BlackListedMenu blackListedMenu;

	@Command(names = "add")
	public void addBlackListPlayer(
		@Sender final Player player,
		final OfflinePlayer offlinePlayer
	) {
		playerService.addBlackListPlayer(player, offlinePlayer);
	}

	@Command(names = "show")
	public void showBlackList(@Sender final Player player) {
		blackListedMenu.openInventory(player);
	}

	@Command(names = "remove")
	public void removeBlackListPlayer(
		@Sender final Player player,
		final OfflinePlayer offlinePlayer
	) {
		playerService.removeBlackListPlayer(player, offlinePlayer);
	}

}
