package io.github.carlosdiamon.expansion;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.uhc.setting.ChapterSetting;
import io.github.carlosdiamon.uhc.setting.TeamSetting;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.InjectAll;

@SuppressWarnings("unused")
public class EspectralPlaceHolderApi
	extends PlaceholderExpansion {

	@Inject private UhcPlayerStorage playerStorage;
	@Inject private ConfigHandler<TeamConfig> teamConfig;
	@Inject private TeamSetting teamSetting;
	@Inject private ChapterSetting chapterSetting;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private Uhc uhc;

	@Override
	public @NotNull String getIdentifier() {
		return "espectral";
	}

	@Override
	public @NotNull String getAuthor() {
		return "CarlosDiamon";
	}

	@Override
	public @NotNull String getVersion() {
		return "1.0";
	}

	@Override
	public boolean persist() {
		return true;
	}

	@Override
	public @Nullable String onRequest(final OfflinePlayer player, @NotNull final String params) {

		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcPlayer == null) {
			return "";
		}

		return switch (params) {
			case "life" -> String.valueOf(uhcPlayer.isLife() ?
			                              "" :
			                              teamConfig.get()
				                              .deathIcon());
			case "kills" -> String.valueOf(uhcPlayer.kills());
			case "chapter" -> String.valueOf(uhc.currentChapter());
			case "current_time" -> parseTime(uhc.currentChapterTime());
			case "max_size" -> String.valueOf(teamSetting.teamSize()
				                                  .value());
			case "friendly_fire" -> String.valueOf(teamSetting.friendlyFire()
				                                       .value());
			case "pvp_chapter" -> String.valueOf(chapterSetting.pvpChapter()
				                                     .value());
			case "final_chapter" -> String.valueOf(chapterSetting.finalChapter());
			default -> handleTeamParams(uhcPlayer, params);
		};
	}

	@SuppressWarnings("deprecation")
	private String handleTeamParams(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final String params
	) {
		final var team = teamStorage.getTeam(uhcPlayer.teamId());

		if (team == null) {
			return "";
		}

		return switch (params) {
			case "team_name" -> team.name();
			case "team_icon" -> team.icon();
			case "team_life" -> String.valueOf(team.isLife());
			case "team_size" -> String.valueOf(team.members()
				                                   .size());
			case "team_kills" -> String.valueOf(team.kills());
			case "team_color" -> String.valueOf(ChatColor.of(team.hexColor()));
			case "team_captain" -> team.captain() != null ?
			                       team.captain()
				                       .username() :
			                       "";
			default -> "";
		};
	}

	private String parseTime(long time) {
		if (time < 0) {
			return "";
		}

		final var hours = time / 3600;
		final var minutes = (time % 3600) / 60;
		final var seconds = time % 60;

		if (hours == 0) {
			return String.format("%02d:%02d", minutes, seconds);
		}

		return String.format("%02d:%02d:%02d", hours, minutes, seconds);
	}
}
