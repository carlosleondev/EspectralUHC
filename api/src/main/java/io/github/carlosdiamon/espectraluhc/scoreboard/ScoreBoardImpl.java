package io.github.carlosdiamon.espectraluhc.scoreboard;

import net.kyori.adventure.text.Component;
import net.megavex.scoreboardlibrary.api.sidebar.Sidebar;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ScoreBoardImpl
	implements ScoreBoard {

	private final String template;
	private final Sidebar sidebar;
	private Player viewer;

	public ScoreBoardImpl(
		@NotNull final Sidebar sidebar,
		@NotNull final String template
	) {
		this.sidebar = sidebar;
		this.template = template;
	}

	@Override
	public void title(final @NotNull Component component) {
		sidebar.title(component);
	}

	@Override
	public void lines(final @NotNull List<Component> components) {
		for (int i = 0; i < components.size(); i++) {
			sidebar.line(i, components.get(i));
		}
	}

	@Override
	public void viewer(@NotNull final Player player) {
		this.viewer = player;
		sidebar.addPlayer(player);
	}

	@Override
	public @NotNull Player viewer() {
		return this.viewer;
	}

	@Override
	public void close() {
		sidebar.close();
	}

	@Override
	public @NotNull String template() {
		return template;
	}

}
