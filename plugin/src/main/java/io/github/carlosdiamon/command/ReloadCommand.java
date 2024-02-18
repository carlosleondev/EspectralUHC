package io.github.carlosdiamon.command;

import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import io.github.carlosdiamon.espectraluhc.lobby.config.LobbyConfig;
import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardConfig;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.scoreboard.ScoreboardManager;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.InjectAll;
import team.unnamed.inject.Named;

import java.util.concurrent.CompletableFuture;

@InjectAll
@Command(names = "configuration", permission = "uhc.config.reload")
public class ReloadCommand
	implements CommandClass {

	private MessageHandler messageHandler;
	private ConfigHandler<BoardConfig> boardConfig;
	private ConfigHandler<LobbyConfig> lobbyConfig;
	private ConfigHandler<ChapterConfig> chapterConfig;
	private ConfigHandler<UhcConfig> uhcConfig;
	private ConfigHandler<TeamConfig> teamConfig;
	private FileConfig langConfig;


	@Named("file_menu") private FileConfig menuConfig;

	@Command(names = "reload")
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
