package io.github.carlosdiamon.espectraluhc.chapter;

import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.player.event.UhcPlayerDeathEvent;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.uhc.event.GameEndEvent;
import io.github.carlosdiamon.espectraluhc.util.InventoryUtil;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

import java.util.List;
import java.util.Objects;

public class ChapterHandleImpl implements ChapterHandle {

	private static final double HEALTH_SCALE = 40;
	@Inject private ConfigHandler<ChapterConfig> configHandler;
	@Inject private ChapterManager chapterManager;
	@Inject private MessageHandler messageHandler;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private GameConfigurationData data;
	@Inject private UhcWorld uhcWorld;
	@Inject private Uhc uhc;

	@Override
	public void applyChapter(final int chapterId) {
		uhc.currentChapter(chapterId);
		final var configuration = configHandler.get()
			                          .module();
		final var players = Bukkit.getOnlinePlayers();

		final var sound = configuration.announceChapterSound();
		messageHandler.send(
			players,
			"chapter.announce",
			sound,
			ComponentArgument.resolveObject(chapterId));

		for (final var uhcPlayer : playerStorage.alivePlayers()) {
			if (uhcPlayer.isOnline()) {
				uhcPlayer.skipChapter(0);
				continue;
			}

			uhcPlayer.incrementSkipChapter();
			if (uhcPlayer.skipChapter() >= configuration.maxChapterSkip()) {
				Bukkit.getPluginManager()
					.callEvent(new UhcPlayerDeathEvent(uhcPlayer, uhcPlayer.offlinePlayer()));
			}
		}

		final var alivePlayers = playerStorage.alivePlayers()
			                         .stream()
			                         .map(UhcPlayer::player)
			                         .filter(Objects::nonNull)
			                         .toList();

		if (uhc.finalChapter() == chapterId && data.drawChapter()) {
			Bukkit.getPluginManager().callEvent(new GameEndEvent());
		} else if (uhc.pvpChapter() == chapterId) {
			messageHandler.send(players, "chapter.pvp-chapter");
		} else if (uhc.healthChapter() == chapterId) {
			applyHealthChapter(alivePlayers);
		}

		final var chapter = chapterManager.chapter(chapterId);

		if (chapter == null) {
			return;
		}

		final var items = chapter.items();
		final var effects = chapter.effects();
		final var border = chapter.border();

		if (!items.isEmpty()) {
			pluginExecutor.run(() -> alivePlayers.forEach(player -> InventoryUtil.addItemsOrDrop(player, items)));
		}

		if (!effects.isEmpty()) {
			pluginExecutor.run(() -> alivePlayers.forEach(player -> player.addPotionEffects(effects)));
		}

		if (border != null && border.size() > 0) {
			pluginExecutor.run(() -> uhcWorld.worlds().forEach(world -> {
				world.getWorldBorder().setSize(border.size() * 2, border.seconds());
			}));
			messageHandler.send(players, "chapter.border-shrink", ComponentArgument.resolveObject(border.size(), PluginUtil.formatTime(border.seconds())));
		}
	}

	private void applyHealthChapter(@NotNull final List<Player> players) {
		final var give = HEALTH_SCALE / 2;
		final var effect = data.effect();
		pluginExecutor.run(() -> players.forEach(player -> {
			final var attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
			if (attribute != null) {
				attribute.setBaseValue(HEALTH_SCALE);
			}

			if (effect != null) {
				player.addPotionEffect(effect);
			}

			player.setHealthScale(HEALTH_SCALE); // update client side ?
			player.setHealth(player.getHealth() + give);
		}));
	}
}
