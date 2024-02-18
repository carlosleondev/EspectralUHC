package io.github.carlosdiamon.scoreboard;

import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.component.resolver.UhcResolver;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreBoard;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreBoardImpl;
import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardTemplate;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.uhc.setting.ChapterSetting;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.megavex.scoreboardlibrary.api.ScoreboardLibrary;
import net.megavex.scoreboardlibrary.api.sidebar.Sidebar;
import net.megavex.scoreboardlibrary.api.sidebar.component.ComponentSidebarLayout;
import net.megavex.scoreboardlibrary.api.sidebar.component.SidebarComponent;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class ScoreBoardBuilder {

	@Inject private ScoreboardLibrary library;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private Formatter formatter;
	@Inject private ChapterSetting setting;
	@Inject private Uhc uhc;

	public ScoreBoard create(
		@NotNull final Player player,
		@NotNull final BoardTemplate template
	) {
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcPlayer == null) {
			throw new IllegalStateException("[ScoreboardBuilder] UhcPlayer not found");
		}

		final var sidebarTitle = SidebarComponent.staticLine(formatter.format(
			template.title(),
			player,
			resolvers(player, uhcPlayer)
		));

		final var maxLines = Math.min(template.lines()
			                              .size(), Sidebar.MAX_LINES);

		final var builder = SidebarComponent.builder();

		for (int i = 0; i < maxLines; i++) {
			final var line = template.lines()
				                 .get(i);
			if (line.isEmpty() || line.isBlank()) {
				builder.addBlankLine();
			} else {
				builder.addComponent(SidebarComponent.dynamicLine(() -> formatter.format(
					line,
					player,
					resolvers(player, uhcPlayer)
				)));
			}
		}

		final var sidebar = library.createSidebar();
		final var lines = builder.build();

		return new ScoreBoardImpl(
			sidebar,
			new ComponentSidebarLayout(sidebarTitle, lines),
			template.identifier());
	}

	private TagResolver resolvers(
		@NotNull final Player player,
		@NotNull final UhcPlayer uhcPlayer
	) {
		final var size = (int) player.getWorld().getWorldBorder().getSize() / 2;
		final var team = teamStorage.getTeam(uhcPlayer.teamId());
		final var duration = setting.durationChapter().value();

		final var resolver = new UhcResolver(uhcPlayer, team);
		return TagResolver.resolver(
			resolver,
			Placeholder.parsed("host", uhc.host()),
			Placeholder.component("life_players", Component.text(playerStorage.lifePlayers().size())),
			Placeholder.component("player_health", Component.text(player.getHealthScale())),
			Placeholder.component("player_name", player.name()),
			Placeholder.component("chapter", Component.text(uhc.currentChapter())),
			Placeholder.parsed("chapter_time", PluginUtil.formatTime(uhc.currentChapterTime())),
			Placeholder.parsed("chapter_left", PluginUtil.formatTime(((long) duration * uhc.currentChapter()) - uhc.currentChapterTime())), // ._.xd
			Placeholder.parsed("world_border", String.valueOf(size))
		);
	}
}
