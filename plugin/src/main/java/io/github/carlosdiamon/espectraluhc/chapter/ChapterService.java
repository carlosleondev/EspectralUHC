package io.github.carlosdiamon.espectraluhc.chapter;

import io.github.carlosdiamon.espectraluhc.chapter.config.DefaultChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.HashSet;

@Singleton
public class ChapterService {

	@Inject private ConfigHandler<DefaultChapterConfig> defaults;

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
		data.levelEffect(resis);
		messageHandler.send(player, "command.chapter.health-effect", DecorationType.SUCCESS, resolver);
	}

	public void addEffect(
		@NotNull final Player player,
		final int chapterId,
		@NotNull final PotionEffect effect
	) {
		final var resolver = ComponentArgument.resolveObject(chapterId);
		if (!uhc.isValidChapter(chapterId)) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolver);
			return;
		}

		var chapter = chapterManager.chapter(chapterId);

		if (chapter == null) {
			chapter = new Chapter(chapterId);
			chapterManager.addChapter(chapter);
		}
		chapter.addEffect(effect);
		messageHandler.send(
			player,
			"chapter.effect.add",
			DecorationType.SUCCESS,
			ComponentArgument.resolveObject(
				effect.getType().getKey().getKey(),
				chapterId
			)
		);
	}

	public void removeEffect(
		@NotNull final Player player,
		final int chapterId,
		@NotNull final PotionEffectType type
	) {
		final var resolver = ComponentArgument.resolveObject(chapterId);
		if (!uhc.isValidChapter(chapterId)) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolver);
			return;
		}

		var chapter = chapterManager.chapter(chapterId);

		if (chapter == null) {
			messageHandler.send(player, "chapter.error.not-found", DecorationType.ERROR, resolver);
			return;
		}

		if (chapter.removeEffect(type)) {
			messageHandler.send(player, "chapter.effect.remove", DecorationType.ERROR, ComponentArgument.resolveObject(type.getKey().getKey(), chapterId));
		} else {
			messageHandler.send(player, "chapter.error.no-change", DecorationType.ERROR);
		}

	}

	public void chapterHealth(
		@NotNull final Player player,
		final int chapterId
	) {
		final var resolver = ComponentArgument.resolveObject(chapterId);
		if (!uhc.isValidChapter(chapterId)) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolver);
			return;
		}
		uhc.healthChapter(chapterId);
		messageHandler.send(player, "command.chapter.health-chapter", DecorationType.SUCCESS,
		                    resolver);
	}

	public void chapterDuration(
		@NotNull final Player player,
		final int seconds
	) {
		if (seconds < 1) {
			messageHandler.send(player, "chapter.error.invalid-time", DecorationType.ERROR);
			return;
		}

		uhc.durationChapter(seconds);
		messageHandler.send(player, "command.chapter.duration", DecorationType.SUCCESS,
		                    ComponentArgument.resolveObject(PluginUtil.formatTime(seconds)));
	}

	public void chapterCurrent(
		@Sender Player player,
		int chapterId
	) {
		if (uhc.stage() != Stage.UHC) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(chapterId);

		if (!uhc.isValidChapter(chapterId)) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolver);
			return;
		}

		chapterHandle.applyChapter(chapterId);
		uhc.currentChapterTime(((chapterId - 1) * uhc.durationChapter()) + 1);
		messageHandler.send(player, "command.chapter.set", DecorationType.SUCCESS, resolver);
	}

	public void chapterPvp(@Sender Player player, int chapterId) {
		final var resolve = ComponentArgument.resolveObject(chapterId);
		if (!uhc.isValidChapter(chapterId)) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolve);
			return;
		}
		uhc.pvpChapter(chapterId);
		messageHandler.send(player, "command.chapter.pvp-chapter", DecorationType.SUCCESS, resolve);
	}

	public void addBorder(
		@NotNull final Player player,
		final int chapterId,
		final int borderSize,
		final int seconds
	) {
		if (!uhc.isValidChapter(chapterId)) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, ComponentArgument.resolveObject(chapterId));
			return;
		}

		var chapter = chapterManager.chapter(chapterId);
		final var resolver = ComponentArgument.resolveObject(
			chapterId,
			borderSize,
			PluginUtil.formatTime(seconds)
		);

		final var border = new Chapter.ChapterBorder(borderSize, seconds);

		if (chapter == null) {
			chapter = new Chapter(chapterId, border);
			chapterManager.addChapter(chapter);
		} else {
			chapter.border(border);
		}
		messageHandler.send(player, "chapter.border.apply", DecorationType.SUCCESS, resolver);
	}

	public void removeBorder(
		@NotNull final Player player,
		final int chapterId
	) {
		final var resolver = ComponentArgument.resolveObject(chapterId);
		if (!uhc.isValidChapter(chapterId)) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR, resolver);
			return;
		}

		final var chapter = chapterManager.chapter(chapterId);

		if (chapter == null || chapter.border() == null) {
			messageHandler.send(player, "chapter.error.no-change", DecorationType.ERROR, resolver);
			return;
		}

		chapter.border(null);
		messageHandler.send(player, "chapter.border.remove", DecorationType.SUCCESS, resolver);
	}

	public void safeDefaultChapters(@NotNull final Player player) {
		final var config = defaults.get();
		chapterManager.allChapters().forEach(c -> System.out.println(c.getId()));
		config.setChapters(new HashSet<>(chapterManager.allChapters()));
		defaults.update();
		messageHandler.send(
			player,
			"command.chapter.default-chapters",
			DecorationType.SUCCESS,
			ComponentArgument.resolveObject(chapterManager.allChapters().size())
		);
	}

}
