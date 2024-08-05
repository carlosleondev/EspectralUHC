package io.github.carlosdiamon.espectraluhc.command.subcommand;

import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardConfig;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.world.config.WorldConfig;
import org.bukkit.entity.Player;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.annotation.Command;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;

import java.util.concurrent.CompletableFuture;

@Command(names = "reload", permission = "uhc.config.reload")
public class ReloadCommand
	implements CommandClass {

	@Inject private MessageHandler messageHandler;
	@Inject private ConfigHandler<BoardConfig> boardConfig;
	@Inject private ConfigHandler<WorldConfig> worldConfig;
	@Inject private ConfigHandler<ChapterConfig> chapterConfig;
	@Inject private ConfigHandler<UhcConfig> uhcConfig;
	@Inject private ConfigHandler<TeamConfig> teamConfig;
	@Inject private FileConfig langConfig;
	@Inject @Named("file_menu") private FileConfig menuConfig;

	@Command(names = "")
	public void reload(@Sender Player sender) {
		CompletableFuture.allOf(
				boardConfig.reload(),
				worldConfig.reload(),
				chapterConfig.reload(),
				uhcConfig.reload(),
				teamConfig.reload(),
				langConfig.reload(),
				menuConfig.reload()
			)
			.thenAccept(result -> messageHandler.send(sender, "command.reload", DecorationType.SUCCESS));
	}
}
