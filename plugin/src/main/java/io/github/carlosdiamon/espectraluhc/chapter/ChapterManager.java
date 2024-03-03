package io.github.carlosdiamon.espectraluhc.chapter;

import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config.ChapterBorder;
import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.event.GameDrawEvent;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.InventoryUtil;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ChapterManager {

	private final double EXTRA_HEART = 20.0D;
	private final ConfigHandler<ChapterConfig> configHandler;
	@Inject private GameConfigurationData gameConfigurationData;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private MessageHandler messageHandler;
	@Inject private UhcPlayerStorage storage;
	@Inject private UhcWorld uhcWorld;
	private final Logger logger;
	@Inject private Uhc uhc;

	private final Chapters chapters;

	@Inject
	public ChapterManager(
		final ConfigHandler<ChapterConfig> configHandler,
		final Logger logger
	) {
		this.configHandler = configHandler;
		this.logger = logger;
		this.chapters = new Chapters();
		final var customChapters = configHandler.get().customChapters();

		customChapters.forEach(chapter -> {
			chapters.addChapter(chapter);
			logger.info("Loaded Config {} chapter: ", chapter.chapterId());
		});

		final var borders = configHandler.get().border();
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

		final var announceSound = config.module().announceChapterSound();

		if (announceSound != null) {
			Bukkit.getOnlinePlayers().forEach(player -> player.playSound(announceSound));
		}

		if (chapterId == uhc.finalChapter()) { // draw
			Bukkit.getPluginManager().callEvent(new GameDrawEvent(new ArrayList<>(uhcPlayers)));
			Bukkit.getScheduler().cancelTask(uhc.taskId());
			return;
		}

		if (chapterId == uhc.pvpChapter()) {
			messageHandler.send(
				Bukkit.getOnlinePlayers(),
				"chapter.pvp-chapter",
				DecorationType.INFO
			);
			final var sound = config.module().pvpChapterSound();
			if (sound != null) {
				Bukkit.getOnlinePlayers().forEach(player -> player.playSound(sound));
			}
		}

		final var players = uhcPlayers.stream().map(UhcPlayer::player).toList();

		if (chapterId == uhc.healthChapter()) {
			addHealth(players);
			messageHandler.send(Bukkit.getOnlinePlayers(), "chapter.double-health", DecorationType.INFO);
		}

		final var chapter = chapters.getChapter(chapterId);

		if (chapter != null) {
			pluginExecutor.run(() -> {
				chapter.items()
					.forEach(item -> {
						final var itemStack = item.clone();
						players
							.forEach(player -> InventoryUtil.addItemsOrDrop(player, itemStack));
					});

				chapter.effects()
					.forEach(effect -> Bukkit.getOnlinePlayers()
						                   .forEach(player -> player.addPotionEffect(effect)));
			});
		}

		final var chapterBorder = chapters.getBorder(chapterId);

		if (chapterBorder == null) {
			return;
		}

		final var size = chapterBorder.size();
		final var seconds = chapterBorder.seconds();

		uhcWorld.worldsNotIgnored().forEach(world -> world.getWorldBorder().setSize(size * 2, seconds));
		messageHandler.send(
			Bukkit.getOnlinePlayers(),
			"chapter.border-shrink",
			DecorationType.INFO,
			ComponentArgument.resolveObject(size, PluginUtil.formatTime(seconds))
		);
	}

	private void addHealth(@NotNull final List<Player> players) {
		pluginExecutor.runLater(() -> {
			final var effect = gameConfigurationData.effect();
			players.forEach(player -> {
				final var attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
				if (attribute != null) {
					attribute.setBaseValue(attribute.getBaseValue() + EXTRA_HEART);
					player.setHealth(player.getHealth() + EXTRA_HEART);
					player.setHealthScale(player.getHealthScale() + EXTRA_HEART); // client side
					player.sendHealthUpdate();
				}

				if (effect != null) {
					player.addPotionEffect(effect);
				}

			});
		}, 3);
	}

	public Chapters chapters() {
		return chapters;
	}

}
