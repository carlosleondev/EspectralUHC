package io.github.carlosdiamon.espectraluhc.expansion;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.format.NamedTextColor;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

@SuppressWarnings("unused")
public class EspectralPlaceHolderApi
	extends PlaceholderExpansion {

	@Inject private UhcPlayerStorage playerStorage;
	@Inject private ConfigHandler<TeamConfig> teamConfig;
	@Inject private TeamConfigurationData teamConfigurationData;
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
			case "life" -> String.valueOf(uhcPlayer.isLife() ? "" : teamConfig.get().module().deathIcon());
			case "kills" -> String.valueOf(uhcPlayer.kills());
			case "chapter" -> String.valueOf(uhc.currentChapter());
			case "current_time" -> parseTime(uhc.currentChapterTime());
			case "team_max_size" -> String.valueOf(teamConfigurationData.teamSize());
			case "friendly_fire" -> String.valueOf(teamConfigurationData.friendlyFire()
				                                       );
			case "pvp_chapter" -> String.valueOf(uhc.pvpChapter());
			case "final_chapter" -> String.valueOf(uhc.finalChapter());
			default -> handleTeamParams(uhcPlayer, params);
		};
	}

	@SuppressWarnings("deprecation")
	private String handleTeamParams(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final String params
	) {
		final var team = teamStorage.getTeam(uhcPlayer.teamId());

		return switch (params) {
			case "team_name" -> team != null ? team.name() : "";
			case "team_icon" -> {
				if (team == null) {
					yield "";
				}

				if (!uhcPlayer.isLife()) {
					yield teamConfig.get().module().deathIcon();
				} else {
					yield team.icon();
				}
			}
			case "team_life" -> team != null ? String.valueOf(team.isLife()) : "";
			case "team_size" -> team != null ? String.valueOf(team.members().size()) : "0";
			case "team_kills" -> team != null ? String.valueOf(team.kills()) : "0";
			case "team_color" -> team != null ? String.valueOf(ChatColor.of(team.hexColor())) :
			                     String.valueOf(ChatColor.of(NamedTextColor.GRAY.asHexString()));
			case "team_captain" -> team != null && team.captain() != null ?
			                       team.captain().username() : "";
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
