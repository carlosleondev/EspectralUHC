package io.github.carlosdiamon.espectraluhc.espectraluhc.scoreboard.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.List;

@ConfigSerializable
@SuppressWarnings("FieldMayBeFinal")
public final class BoardConfig {

	@Comment("The amount of ticks between each scoreboard update.")
	private int ticks = 10;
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

	public int ticks() {
		return ticks;
	}
	
}
