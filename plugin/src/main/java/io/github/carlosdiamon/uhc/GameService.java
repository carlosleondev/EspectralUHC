package io.github.carlosdiamon.uhc;

import io.github.carlosdiamon.chapter.Chapters;
import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterBorder;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.uhc.setting.ChapterSetting;
import io.github.carlosdiamon.uhc.setting.GameSetting;
import io.github.carlosdiamon.uhc.setting.TeamSetting;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class GameService {

	@Inject private GameSetting gameSetting;
	@Inject private ChapterSetting chapterSetting;
	@Inject private TeamSetting teamSetting;
	@Inject private Chapters chapters;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private Uhc uhc;
	@Inject private MessageHandler messageHandler;

	public void infoGame(@NotNull final Player player) {

		final var resolver = TagResolver.resolver(
			Placeholder.parsed("uhc_border", String.valueOf(gameSetting.borderSize().value())),
			Placeholder.parsed("chapter_duration", PluginUtil.formatTime(chapterSetting.durationChapter().value())),
			Placeholder.parsed("chapter_pvp", String.valueOf(chapterSetting.pvpChapter().value())),
			Placeholder.parsed("chapter_health", String.valueOf(chapterSetting.doubleHealthChapter().value())),
			Placeholder.component("scatter_type", ComponentUtil.parserObject(gameSetting.randomLocation().value())),
			Placeholder.component("friendly_fire", ComponentUtil.parserObject(teamSetting.friendlyFire().value())),
			Placeholder.parsed("team_size", String.valueOf(teamSetting.teamSize().value())),
			Placeholder.component("team_enabled", ComponentUtil.parserObject(teamSetting.createTeam().value())),
			Placeholder.component("team_inventory", ComponentUtil.parserObject(teamSetting.teamInventory().value())),
			Placeholder.parsed("teams", String.valueOf(teamStorage.allTeams().size())),
			Placeholder.parsed("chapters", String.valueOf(chapters.allChapters().size())),
			ComponentArgument.resolve(uhc)
		);

		messageHandler.replacingManyList(player, "game.info", resolver).forEach(player::sendMessage);
	}

	public void chapterBorder(
		@NotNull final Player player,
		final int chapter,
		final int borderSize,
		final int ticks
	) {
		if (chapter < 1 || chapter > chapterSetting.finalChapter()) {
			messageHandler.send(player, "chapter.error.invalid-chapter", DecorationType.ERROR);
			return;
		}

		if (borderSize < 1 || ticks < 1) {
			chapters.removeBorder(chapter);
			messageHandler.send(player, "chapter.border.remove", DecorationType.INFO);
			return;
		}
		chapters.putBorder(chapter, new ChapterBorder(chapter, borderSize, ticks));
	}

}
