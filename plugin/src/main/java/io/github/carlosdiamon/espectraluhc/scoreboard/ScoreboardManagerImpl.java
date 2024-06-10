package io.github.carlosdiamon.espectraluhc.scoreboard;

import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardTemplate;
import net.megavex.scoreboardlibrary.api.ScoreboardLibrary;
import net.megavex.scoreboardlibrary.api.sidebar.Sidebar;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ScoreboardManagerImpl implements ScoreboardManager {

	private final Map<UUID, ScoreBoard> players;
	private final Map<String, BoardTemplate> templates;
	@Inject private ScoreboardLibrary scoreboardLibrary;
	@Inject private Logger logger;
	@Inject private Formatter formatter;
	@Inject private PlaceholderHelper placeholderHelper; // ._.xd


	@Inject
	public ScoreboardManagerImpl(final PluginExecutor pluginExecutor) {
		this.players = new ConcurrentHashMap<>();
		this.templates = new ConcurrentHashMap<>();

		pluginExecutor.timerAsync(() -> players.values().forEach(this::updateBoard),
		                          1L, 20L
		);
	}

	@Override
	public void assignBoard(final @NonNull Player player, final @NonNull String templateId) {
		var scoreBoard = players.get(player.getUniqueId());

		if (scoreBoard != null) {
			scoreBoard.close();
		}

		final var sidebar = scoreboardLibrary.createSidebar();

		scoreBoard = new ScoreBoardImpl(sidebar, templateId);

		scoreBoard.viewer(player);
		this.players.put(player.getUniqueId(), scoreBoard);
	}

	private void updateBoard(@NonNull final ScoreBoard scoreBoard) {
		final var template = this.templates.get(scoreBoard.template());

		if (template == null) {
			logger.warn("[ScoreboardManager] Template {} not found.", scoreBoard.template());
			scoreBoard.close();
			return;
		}

		final var viewer = scoreBoard.viewer();

		final var resolver = placeholderHelper.resolver(viewer);
		scoreBoard.title(formatter.format(template.title(), viewer, resolver));

		final var lines = template.lines().stream()
			                  .map(line -> formatter.format(line, viewer, resolver))
			                  .limit(Sidebar.MAX_LINES)
			                  .toList();
		scoreBoard.lines(lines);
	}

	@Override
	public void disableBoard(final @NonNull Player player) {
		final var board = this.players.remove(player.getUniqueId());

		if (board != null) {
			board.close();
		}

	}

	@Override
	public void registerTemplate(final @NonNull BoardTemplate template) {
		this.templates.put(template.identifier(), template);
		logger.info("[ScoreboardManager] Registered template {}.", template.identifier());
	}

	@Override
	public @Nullable BoardTemplate template(final @NonNull String id) {
		return this.templates.get(id);
	}

	@Override
	public void clear() {
		players.values().forEach(ScoreBoard::close);
	}
}
