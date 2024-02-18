package io.github.carlosdiamon.command;

import io.github.carlosdiamon.command.subcommand.ReviveCommand;
import io.github.carlosdiamon.command.subcommand.ScatterCommand;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcManager;
import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import io.github.carlosdiamon.gui.menu.GameMenu;
import io.github.carlosdiamon.uhc.GameService;
import io.github.carlosdiamon.world.UhcWorld;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.SubCommandClasses;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = { "uhc", "host" }, permission = "uhc.host")
@SubCommandClasses({ReviveCommand.class, ScatterCommand.class})
public class UhcCommand
	implements CommandClass {

	@Inject private UhcManager uhcManager;
	@Inject private GameMenu menu;
	@Inject private Lobby lobby;
	@Inject private Uhc uhc;
	@Inject private GameService gameService;
	@Inject private UhcWorld uhcWorld;
	@Inject private MessageHandler messageHandler;

	@Command(names = "lobby")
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

	@Command(names = "info")
	public void info(@Sender final Player player) {
		gameService.infoGame(player);
	}

	@Command(names = "host")
	public void host(@Sender final Player player) {
		uhc.host(player.getName());
	}

	@Command(names = "menu")
	public void menu(@Sender final Player player) {
		menu.create(player);
	}

	@Command(names = "start")
	public void start(@Sender final Player player) {
		uhcManager.uhcStart(player);
	}

	@Command(names = "stop")
	public void stop(@Sender final Player player) {
		uhcManager.uhcStop(player);
	}
}
