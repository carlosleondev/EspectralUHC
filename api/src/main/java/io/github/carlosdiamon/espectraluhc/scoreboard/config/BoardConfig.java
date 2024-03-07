package io.github.carlosdiamon.espectraluhc.scoreboard.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.List;

@ConfigSerializable
@SuppressWarnings("FieldMayBeFinal")
public final class BoardConfig {

	private List<BoardTemplate> scoreboards = List.of(
		new BoardTemplate(
			"lobby",
			"<gold><bold>UHC ESPECTRAL",
			List.of(
				"<color:#1cb048>Hoster:",
				"<red><bold>* <white><host>",
				"",
				"<color:#00b4e0>Tu Equipo:",
				"<gold>>> <gray><team_name>",
				"",
				"<color:#4a698c>Jugadores Conectados: <white><server_online>"
			)
		),
		new BoardTemplate(
			"uhc",
			"<gold><bold>UHC ESPECTRAL",
			List.of(
				"<color:#1cb048>Episodio: <white><chapter>",
				"",
				"<color:#00b4e0>Tu Equipo:",
				"<gold>>> <gray><team_name>",
				"<member_health>",
				"",
				"<color:#4a698c>Tiempo Acumulado:",
				"<white><chapter_time>",
				"",
				"<color:#1cb048>Tiempo Restante: ",
				"<chapter_left>",
				"",
				"<color:#d1d5dc>Borde:<white> <world_border>"
			)
		),
		new BoardTemplate(
			"end",
			"<gold><bold>UHC ESPECTRAL",
			List.of(
				"<color:#1cb048>Episodio: <white><chapter>",
				"",
				"<color:#00b4e0>Tu Equipo:",
				"<gold>>> <gray><team_name>",
				"",
				"<color:#4a698c>Tiempo Acumulado:",
				"<white><chapter_time>",
				"",
				"<color:#1cb048>Tiempo Restante: ",
				"<chapter_left>",
				"",
				"<dark_red><bold> Kills: <player_kills>"
			)
		)
	);

	public List<BoardTemplate> scoreboards() {
		return scoreboards;
	}

}
