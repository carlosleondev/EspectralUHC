package io.github.carlosdiamon.espectraluhc.uhc;

import io.github.carlosdiamon.espectraluhc.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.chapter.Chapters;
import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config.ChapterBorder;
import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.ComponentUtil;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class GameService {

	private static final int TIME_LIMIT = 1200;

	@Inject private GameConfigurationData data;
	@Inject private TeamConfigurationData teamConfigurationData;
	@Inject private Chapters chapters;
	@Inject private ChapterManager chapterManager;
	@Inject private ConfigHandler<ChapterConfig> configHandler;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private Uhc uhc;
	@Inject private MessageHandler messageHandler;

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
		if (seconds <= TIME_LIMIT && uhc.finalChapter() > 6) {
			uhc.finalChapter(defaultFinal - 6);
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

		uhc.currentChapter(chapterId);
		chapterManager.applyChapter(chapterId);
		uhc.currentChapterTime((chapterId - 1) * uhc.durationChapter());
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
		final int chapter,
		final int borderSize,
		final int seconds
	) {
		if (chapter < 1 || chapter > uhc.finalChapter()) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR);
			return;
		}

		if (seconds < 1) {
			chapters.removeBorder(chapter);
			messageHandler.send(player, "chapter.border.remove", DecorationType.INFO);
			return;
		}

		chapters.putBorder(chapter, new ChapterBorder(chapter, borderSize, seconds));
	}

	public void infoGame(@NotNull final Player player) {

		final var resolver = TagResolver.resolver(
			Placeholder.parsed("uhc_border", String.valueOf(data.borderSize())),
			Placeholder.parsed("chapter_duration", PluginUtil.formatTime(uhc.durationChapter())),
			Placeholder.parsed("chapter_pvp", String.valueOf(uhc.pvpChapter())),
			Placeholder.parsed("chapter_final", String.valueOf(uhc.finalChapter())),
			Placeholder.parsed("chapter_health", String.valueOf(uhc.healthChapter())),
			Placeholder.component("scatter_type", ComponentUtil.parserObject(data.randomLocation())),
			Placeholder.component("friendly_fire", ComponentUtil.parserObject(teamConfigurationData.friendlyFire())),
			Placeholder.parsed("team_size", String.valueOf(teamConfigurationData.teamSize())),
			Placeholder.component("team_enabled", ComponentUtil.parserObject(teamConfigurationData.createTeam())),
			Placeholder.component("team_inventory", ComponentUtil.parserObject(teamConfigurationData.teamInventory())),
			Placeholder.parsed("teams", String.valueOf(teamStorage.teams().size())),
			Placeholder.parsed("chapters", String.valueOf(chapters.allChapters().size())),
			ComponentArgument.resolve(uhc)
		);

		messageHandler.replacingManyList(player, "game.info", resolver).forEach(player::sendMessage);
	}
}
