package io.github.carlosdiamon.espectraluhc.chapter;

import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class ChapterService {
	private static final int TIME_LIMIT = 1200; // by coghlan
	@Inject private ConfigHandler<ChapterConfig> configHandler;
	@Inject private MessageHandler messageHandler;
	@Inject private ChapterHandle chapterHandle;
	@Inject private GameConfigurationData data;
	@Inject private ChapterManager chapterManager;
	@Inject private Uhc uhc;

	public void healthEffect(
		@NotNull final Player player,
		final int resis
	) {
		if (resis < -1 || resis > 255) {
			messageHandler.send(player, "game.invalid-arg", DecorationType.ERROR);
			return;
		}
		final var resolver = ComponentArgument.resolveObject(resis);
		data.setLevelEffect(resis);
		messageHandler.send(player, "command.chapter.health-effect", DecorationType.SUCCESS, resolver);
	}


	public void chapterHealth(
		@NotNull final Player player,
		final int chapterId
	) {
		final var resolver = ComponentArgument.resolveObject(chapterId);
		if (chapterId < -1 || chapterId > uhc.finalChapter()) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolver);
			return;
		}
		uhc.healthChapter(chapterId);
		messageHandler.send(player, "command.chapter.health-chapter", DecorationType.SUCCESS, resolver);
	}

	public void chapterDuration(
		@NotNull final Player player,
		final int seconds
	) {
		if (seconds < 1) {
			messageHandler.send(player, "chapter.error.invalid-time", DecorationType.ERROR);
			return;
		}

		final var defaultFinal = configHandler.get().module().finalChapter();

		uhc.durationChapter(seconds);
		if (seconds <= TIME_LIMIT && uhc.finalChapter() > 3) {
			uhc.finalChapter(defaultFinal - 3);
			messageHandler.send(player, "command.chapter.final-chapter", DecorationType.SUCCESS,
			                    ComponentArgument.resolveObject(uhc.finalChapter()));
		} else {
			uhc.finalChapter(defaultFinal);
		}

		messageHandler.send(player, "command.chapter.duration", DecorationType.SUCCESS,
		                    ComponentArgument.resolveObject(PluginUtil.formatTime(seconds)));
	}

	public void chapterCurrent(@Sender Player player, int chapterId) {
		if (uhc.stage() != Stage.UHC) {
			messageHandler.send(player, "chapter.error.not-uhc", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(chapterId);

		if (chapterId < 0 || chapterId > uhc.finalChapter()) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolver);
			return;
		}

		chapterHandle.applyChapter(chapterId);
		uhc.currentChapterTime(((chapterId - 1) * uhc.durationChapter()) + 1);
		messageHandler.send(player, "command.chapter.set", DecorationType.SUCCESS, resolver);
	}

	public void chapterPvp(@Sender Player player, int chapterId) {
		final var resolve = ComponentArgument.resolveObject(chapterId);
		if (chapterId < 0 || chapterId > uhc.finalChapter()) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolve);
			return;
		}
		uhc.pvpChapter(chapterId);
		messageHandler.send(player, "command.chapter.pvp-chapter", DecorationType.SUCCESS, resolve);
	}


	public void chapterBorder(
		@NotNull final Player player,
		final int chapterId,
		final int borderSize,
		final int seconds
	) {
		if (chapterId < 1 || chapterId > uhc.finalChapter()) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR);
			return;
		}

		var chapter = chapterManager.chapter(chapterId);
		final var resolver = ComponentArgument.resolveObject(chapterId, borderSize, PluginUtil.formatTime(seconds));

		if (seconds < 1) {
			if (chapter == null) {
				messageHandler.send(player, "chapter.error.no-change", DecorationType.ERROR);
				return;
			}
			chapter.border(null);
			messageHandler.send(player, "chapter.border.remove", DecorationType.INFO, resolver);
			return;
		}

		final var border = new Chapter.ChapterBorder(borderSize, seconds);

		if (chapter == null) {
			chapter = new Chapter(chapterId, border);
			chapterManager.addChapter(chapter);
		} else {
			chapter.border(border);
		}
		messageHandler.send(player, "chapter.border.apply", DecorationType.SUCCESS, resolver);
	}
}
