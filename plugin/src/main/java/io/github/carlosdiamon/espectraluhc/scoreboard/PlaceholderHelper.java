package io.github.carlosdiamon.espectraluhc.scoreboard;

import io.github.carlosdiamon.espectraluhc.component.resolver.MemberResolver;
import io.github.carlosdiamon.espectraluhc.component.resolver.UhcResolver;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

/**
 * This class can be improved, maybe in the future it will be deleted and can only be used in sidebar
 * with the MiniPlaceHolders plugin, for the moment it solves the problem of placeholders without the
 * need of a plugin if it does not have one.
 */
@Singleton
public class PlaceholderHelper {

	@Inject private ConfigHandler<TeamConfig> configHandler;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private Uhc uhc;
	@Inject private TeamConfigurationData data;

	private final MemberResolver memberResolver;

	public PlaceholderHelper() {
		this.memberResolver = new MemberResolver();
	}

	public @NotNull TagResolver resolver(@NotNull final Player player) {
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcPlayer == null) {
			return TagResolver.empty();
		}

		final var deathIcon = configHandler.get().module().deathIcon();
		final var team = teamStorage.getTeam(uhcPlayer.teamId());
		final var memResolver = memberResolver.resolve(player, team);
		final var userResolver = new UhcResolver(uhcPlayer, team, deathIcon);
		final var world = player.getWorld();
		final var borderSize = (int) world.getWorldBorder().getSize() / 2;

		return TagResolver.builder()
			       .tag("host", Tag.preProcessParsed(uhc.host()))
			       .tag("team_max_size", Tag.selfClosingInserting(ComponentUtil.parserObject(data.teamSize())))
			       .tag("team_creation", Tag.selfClosingInserting(ComponentUtil.parserObject(data.createTeam())))
			       .tag("friendly_fire", Tag.selfClosingInserting(ComponentUtil.parserObject(data.friendlyFire())))
			       .tag("pvp_chapter", Tag.selfClosingInserting(ComponentUtil.parserObject(uhc.pvpChapter())))
			       .tag("health_chapter", Tag.selfClosingInserting(ComponentUtil.parserObject(uhc.healthChapter())))
			       .tag("final_chapter", Tag.selfClosingInserting(ComponentUtil.parserObject(uhc.finalChapter())))
			       .tag("life_players", Tag.selfClosingInserting(ComponentUtil.parserObject(playerStorage.alivePlayers().size())))
			       .tag("player_name", Tag.selfClosingInserting(ComponentUtil.parserObject(player.getName())))
			       .tag("chapter", Tag.selfClosingInserting(ComponentUtil.parserObject(uhc.currentChapter())))
			       .tag("chapter_time", Tag.preProcessParsed(formatTime(uhc.currentChapterTime())))
			       .tag("chapter_left", Tag.preProcessParsed(formatTime(((long) uhc.currentChapter() * uhc.durationChapter()) - uhc.currentChapterTime())))
			       .tag("world", Tag.preProcessParsed(world.getName()))
			       .tag("world_border", Tag.selfClosingInserting(ComponentUtil.parserObject(borderSize)))
			       .resolver(userResolver)
			       .resolver(memResolver)
			       .build();
	}

	private String formatTime(final long totalSeconds) {
		if (totalSeconds < 0) {
			return "00:00";
		}

		final var hours = totalSeconds / 3600;
		final var minutes = (totalSeconds % 3600) / 60;
		final var seconds = totalSeconds % 60;

		if (hours == 0) {
			return "%02d:%02d".formatted(minutes, seconds);
		} else {
			return "%02d:%02d:%02d".formatted(hours, minutes, seconds);
		}
	}

}
