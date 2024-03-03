package io.github.carlosdiamon.espectraluhc.espectraluhc.scoreboard.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.List;

@ConfigSerializable
public class BoardTemplate {

	private String identifier;
	private String title;
	private List<String> lines;

	public BoardTemplate(
		final String identifier,
		final String title,
		final List<String> lines
	) {
		this.identifier = identifier;
		this.title = title;
		this.lines = lines;
	}

	public BoardTemplate() {
	}

	public String identifier() {
		return identifier;
	}

	public String title() {
		return title;
	}

	public List<String> lines() {
		return lines;
	}
}
