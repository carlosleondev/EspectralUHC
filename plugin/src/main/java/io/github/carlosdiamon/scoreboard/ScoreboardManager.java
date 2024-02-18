package io.github.carlosdiamon.scoreboard;

import io.github.carlosdiamon.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreBoard;
import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardConfig;
import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardTemplate;
import org.bukkit.entity.Player;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ScoreboardManager {
	private final ConfigHandler<BoardConfig> configHandler;
	private final Map<String, BoardTemplate> templates;
	private final Map<UUID, ScoreBoard> players;
	private final ScoreBoardBuilder builder;
	private final Logger logger;

	@Inject
	public ScoreboardManager(
		final ConfigHandler<BoardConfig> configHandler,
		final ScoreBoardBuilder builder,
		final PluginExecutor pluginExecutor,
		final Logger logger
	) {
		this.configHandler = configHandler;
		this.templates = new ConcurrentHashMap<>();
		this.players = new ConcurrentHashMap<>();
		this.builder = builder;
		this.logger = logger;

		final var config = configHandler.get();

		templates.clear();
		config.scoreboards().forEach(this::addTemplate);

		pluginExecutor.timerAsync(
			() -> players.values()
				      .forEach(ScoreBoard::update),
			0,
			configHandler.get()
				.ticks()
		);
	}

	public void addPlayer(
		final Player player,
		final String identifier
	) {
		final var template = templates.get(identifier);

		if (template == null) {
			logger.warn("Template {} not found", identifier);
			return;
		}

		final var sc = players.get(player.getUniqueId());

		if (sc != null) {
			sc.removePlayer(player);
			sc.close();
		}

		final var board = builder.create(player, template);
		board.addPlayer(player);

		players.put(player.getUniqueId(), board);
	}

	public void removePlayer(final Player player) {
		final var board = players.remove(player.getUniqueId());

		if (board == null) {
			logger.warn("Player board {} not found", player.getName());
			return;
		}

		board.removePlayer(player);
		board.close();
	}

	public void addTemplate(final BoardTemplate template) {
		templates.put(template.identifier(), template);
	}

	public void removeTemplate(final String identifier) {
		templates.remove(identifier);
	}

}
