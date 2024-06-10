package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.command.subcommand.LobbyCommand;
import io.github.carlosdiamon.espectraluhc.command.subcommand.ReloadCommand;
import io.github.carlosdiamon.espectraluhc.gui.menu.game.GameInfoMenu;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcManager;
import io.github.carlosdiamon.espectraluhc.gui.menu.GameMenu;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.OptArg;
import me.fixeddev.commandflow.annotated.annotation.SubCommandClasses;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = { "uhc", "host" }, permission = "espectral.host")
@SubCommandClasses({ReloadCommand.class, LobbyCommand.class})
public class UhcCommand
	implements CommandClass {

	@Inject private UhcManager uhcManager;
	@Inject private GameMenu menu;
	@Inject private Uhc uhc;
	@Inject private GameInfoMenu gameInfoMenu;

	@Command(names = "info", desc = "Show the game information.")
	public void info(@Sender final Player player) {
		gameInfoMenu.create(player);
	}

	@Command(names = "host", desc = "Host the game placeholder.")
	public void host(
		@Sender final Player player,
		@OptArg() final String name
	) {
		uhc.host(name == null ? player.getName() : name);
	}

	@Command(names = "menu", desc = "Open the game menu.")
	public void menu(@Sender final Player player) {
		menu.create(player);
	}

	@Command(names = "start", desc = "Start the game.")
	public void start(@Sender final Player player) {
		uhcManager.startGame(player);
	}

	@Command(names = "stop", desc = "Stop the game.")
	public void stop(@Sender final Player player) {
		uhcManager.stopGame(player);
	}
}
