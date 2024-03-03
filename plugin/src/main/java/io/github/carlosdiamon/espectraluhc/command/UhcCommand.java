package io.github.carlosdiamon.espectraluhc.command;

import io.github.carlosdiamon.espectraluhc.command.subcommand.ReloadCommand;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.UhcManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.espectraluhc.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.uhc.GameService;
import io.github.carlosdiamon.espectraluhc.gui.menu.GameMenu;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.SubCommandClasses;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = { "uhc", "host" }, permission = "espectral.host")
@SubCommandClasses({ReloadCommand.class})
public class UhcCommand
	implements CommandClass {

	@Inject private UhcManager uhcManager;
	@Inject private GameMenu menu;
	@Inject private Lobby lobby;
	@Inject private Uhc uhc;
	@Inject private GameService gameService;
	@Inject private UhcWorld uhcWorld;
	@Inject private MessageHandler messageHandler;

	@Command(names = "lobby", permission = "espectral.host.lobby", desc = "Teleport all players to the lobby.")
	public void lobby(@Sender final Player player) {
		final var world = uhcWorld.world();
		if (world == null) {
			messageHandler.send(
				player,
				"world.error.not.found",
				DecorationType.ERROR,
				ComponentArgument.resolveObject(uhcWorld.name()));
			return;
		}

		lobby.build(uhcWorld.world())
			.thenAccept(location -> Bukkit.getOnlinePlayers()
				                        .forEach(ref -> TeleportUtil.teleportPlayer(ref, location)));
	}

	@Command(names = "info", desc = "Show the game information.")
	public void info(@Sender final Player player) {
		gameService.infoGame(player);
	}

	@Command(names = "host", desc = "Host the game placeholder.")
	public void host(@Sender final Player player) {
		uhc.host(player.getName());
	}

	@Command(names = "menu", desc = "Open the game menu.")
	public void menu(@Sender final Player player) {
		menu.create(player);
	}

	@Command(names = "start", desc = "Start the game.")
	public void start(@Sender final Player player) {
		uhcManager.uhcStart(player);
	}

	@Command(names = "stop", desc = "Stop the game.")
	public void stop(@Sender final Player player) {
		uhcManager.uhcStop(player);
	}
}
