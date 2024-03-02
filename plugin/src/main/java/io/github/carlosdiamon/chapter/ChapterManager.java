package io.github.carlosdiamon.chapter;

import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterBorder;
import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameDrawEvent;
import io.github.carlosdiamon.espectraluhc.util.InventoryUtil;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.world.UhcWorld;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

public class ChapterManager {


	private final ConfigHandler<ChapterConfig> configHandler;
	private final MessageHandler messageHandler;
	private final UhcPlayerStorage storage;
	private final UhcWorld uhcWorld;
	private final Logger logger;
	private final Uhc uhc;

	private final Chapters chapters;

	@Inject
	public ChapterManager(
		final ConfigHandler<ChapterConfig> configHandler,
		final MessageHandler messageHandler,
		final UhcPlayerStorage storage,
		final UhcWorld uhcWorld,
		final Logger logger,
		final Uhc uhc
	) {
		this.messageHandler = messageHandler;
		this.chapters = new Chapters();
		this.uhcWorld = uhcWorld;
		this.storage = storage;
		this.logger = logger;
		this.uhc = uhc;
		final var customChapters = configHandler.get()
			                           .customChapters();

		customChapters.forEach(chapter -> {
			chapters.addChapter(chapter);
			logger.info("Loaded Config {} chapter: ", chapter.chapterId());
		});

		final var borders = configHandler.get().border();
		this.configHandler = configHandler;
		chapters.border(borders.stream().collect(Collectors.toMap(ChapterBorder::chapterId, border -> border)));
	}

	public void applyChapter(final int chapterId) {
		if (chapterId < 1 || chapterId > uhc.finalChapter()) {
			logger.error("Chapter {} does not exist", chapterId);
			return;
		}

		final var uhcPlayers = storage.lifePlayers();

		uhc.currentChapter(chapterId);

		messageHandler.send(
			Bukkit.getOnlinePlayers(),
			"chapter.announce",
			DecorationType.INFO,
			ComponentArgument.resolveObject(chapterId)
		);

		final var config = configHandler.get();

		final var announceSound = config.getModule().announceChapterSound();

		if (announceSound != null) {
			Bukkit.getOnlinePlayers().forEach(player -> player.playSound(announceSound));
		}

		if (chapterId == uhc.finalChapter()) { // draw
			Bukkit.getPluginManager().callEvent(new GameDrawEvent(new ArrayList<>(uhcPlayers)));
			return;
		}

		if (chapterId == uhc.pvpChapter()) {
			messageHandler.send(
				Bukkit.getOnlinePlayers(),
				"chapter.pvp-chapter",
				DecorationType.INFO
			);
			final var sound = config.getModule().pvpChapterSound();
			if (sound != null) {
				Bukkit.getOnlinePlayers().forEach(player -> player.playSound(sound));
			}
		}

		final var players = uhcPlayers.stream().map(UhcPlayer::player).toList();

		if (chapterId == uhc.healthChapter()) {
			players.forEach(player -> Objects.requireNonNull(player.getAttribute(Attribute.GENERIC_MAX_HEALTH))
				                          .setBaseValue(40.0));
			messageHandler.send(
				Bukkit.getOnlinePlayers(),
				"chapter.double-health",
				DecorationType.INFO
			);
		}

		final var chapter = chapters.getChapter(chapterId);

		if (chapter != null) {
			chapter.items()
				.forEach(item -> {
					final var itemStack = item.clone();
					players
						.forEach(player -> InventoryUtil.addItemsOrDrop(player, itemStack));
				});

			chapter.effects()
				.forEach(effect -> Bukkit.getOnlinePlayers()
					                   .forEach(player -> player.addPotionEffect(effect)));
		}

		final var chapterBorder = chapters.getBorder(chapterId);

		if (chapterBorder == null) {
			return;
		}

		final var size = chapterBorder.size();
		final var seconds = chapterBorder.seconds();

		uhcWorld.worldsNotIgnored().forEach(world -> world.getWorldBorder().setSize(size, seconds));
		messageHandler.send(
			Bukkit.getOnlinePlayers(),
			"border-shrink",
			DecorationType.INFO,
			ComponentArgument.resolveObject(size, PluginUtil.formatTime(seconds))
		);
	}

	public Chapters chapters() {
		return chapters;
	}

}
