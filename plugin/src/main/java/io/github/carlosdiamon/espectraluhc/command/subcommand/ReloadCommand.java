package io.github.carlosdiamon.espectraluhc.command.subcommand;

import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.FileConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.scoreboard.config.BoardConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.lobby.config.LobbyConfig;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;

import java.util.concurrent.CompletableFuture;

@Command(names = "reload", permission = "uhc.config.reload")
public class ReloadCommand
	implements CommandClass {

	@Inject private MessageHandler messageHandler;
	@Inject private ConfigHandler<BoardConfig> boardConfig;
	@Inject private ConfigHandler<LobbyConfig> lobbyConfig;
	@Inject private ConfigHandler<ChapterConfig> chapterConfig;
	@Inject private ConfigHandler<UhcConfig> uhcConfig;
	@Inject private ConfigHandler<TeamConfig> teamConfig;
	@Inject private FileConfig langConfig;
	@Inject @Named("file_menu") private FileConfig menuConfig;

	@Command(names = "")
	public void reload(@Sender Player sender) {
		CompletableFuture.allOf(
				boardConfig.reload(),
				lobbyConfig.reload(),
				chapterConfig.reload(),
				uhcConfig.reload(),
				teamConfig.reload(),
				langConfig.reload(),
				menuConfig.reload()
			)
			.thenAccept(result -> messageHandler.send(sender, "command.reload", DecorationType.SUCCESS));
	}
}
