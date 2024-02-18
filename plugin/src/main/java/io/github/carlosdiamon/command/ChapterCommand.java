package io.github.carlosdiamon.command;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.uhc.GameService;
import io.github.carlosdiamon.uhc.setting.ChapterSetting;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

@Command(names = "chapter", permission = "uhc.host")
public class ChapterCommand implements CommandClass {

	@Inject private ChapterSetting setting;
	@Inject private MessageHandler messageHandler;
	@Inject private GameService gameService;
	@Inject private Uhc uhc;

	@Command(names = "duration", desc = "Set the duration of the chapter.")
	public void chapterDuration(@Sender Player player, int timeInSeconds) {
		final var resolve = ComponentArgument.resolveObject(PluginUtil.formatTime(timeInSeconds));
		if (timeInSeconds < 0) {
			messageHandler.send(player, "chapter.error.invalid-duration", DecorationType.ERROR, resolve);
			return;
		}

		setting.durationChapter().value(timeInSeconds);
		messageHandler.send(player, "command.chapter.duration", DecorationType.SUCCESS, resolve);
	}

	@Command(names = "border", desc = "Set the border of the chapter.")
	public void chapterBorder(@Sender final Player player, final int chapter, final int borderSize, final int ticks) {
		gameService.chapterBorder(player, chapter, borderSize, ticks);
	}

	@Command(names = "pvp", desc = "Set the pvp of the chapter.")
	public void chapterPvp(@Sender Player player, int chapterId) {
		final var resolve = ComponentArgument.resolveObject(chapterId);
		if (chapterId < 0 || chapterId > setting.finalChapter()) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolve);
			return;
		}
		setting.pvpChapter().value(chapterId);
		messageHandler.send(player, "command.chapter.pvp-chapter", DecorationType.SUCCESS, resolve);
	}

	@Command(names = "double-health", desc = "Set the double health of the chapter.")
	public void chapterDoubleHealth(@Sender Player player, int chapterId) {
		final var resolve = ComponentArgument.resolveObject(chapterId);
		if (chapterId < -1 || chapterId > setting.finalChapter()) { // -1 no double health
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolve);
			return;
		}
		setting.doubleHealthChapter().value(chapterId);
		messageHandler.send(player, "command.chapter.double-health", DecorationType.SUCCESS, resolve);
	}

}
