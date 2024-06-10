package io.github.carlosdiamon.espectraluhc.expansion;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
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

	private final static LegacyComponentSerializer LEGACY_COMPONENT_SERIALIZER =
		LegacyComponentSerializer.builder().extractUrls()
			.hexColors()
			.useUnusualXRepeatedCharacterHexFormat()
			.build();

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
			case "current_time" -> PluginUtil.formatTime(uhc.currentChapterTime());
			case "team_max_size" -> String.valueOf(teamConfigurationData.teamSize());
			case "friendly_fire" -> String.valueOf(teamConfigurationData.friendlyFire());
			case "pvp_chapter" -> String.valueOf(uhc.pvpChapter());
			case "final_chapter" -> String.valueOf(uhc.finalChapter());
			default -> handleTeamParams(uhcPlayer, params);
		};
	}

	private String handleTeamParams(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final String params
	) {
		final var team = teamStorage.getTeam(uhcPlayer.teamId());
		final var owner = team != null ? team.owner() : null;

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
			case "team_color" -> team != null ? parseColor(team.color().kyori()) : parseColor(NamedTextColor.GRAY);
			case "team_captain" -> owner != null ? owner.toString() : "";
			default -> "";
		};
	}

	private String parseColor(final TextColor color) {
		return "&" + color.asHexString();
	}

}
