package io.github.carlosdiamon.espectraluhc.espectraluhc.scoreboard;

import net.megavex.scoreboardlibrary.api.sidebar.Sidebar;
import net.megavex.scoreboardlibrary.api.sidebar.component.ComponentSidebarLayout;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class ScoreBoardImpl
	implements ScoreBoard {

	private final String identifier;
	private final Sidebar sidebar;
	private final ComponentSidebarLayout layout;

	public ScoreBoardImpl(
		@NotNull final Sidebar sidebar,
		@NotNull final ComponentSidebarLayout layout,
		@NotNull final String identifier
	) {
		this.sidebar = sidebar;
		this.layout = layout;
		this.identifier = identifier;

		update();
	}

	@Override
	public void update() {
		layout.apply(sidebar);
	}

	@Override
	public void addPlayer(final @NotNull Player player) {
		sidebar.addPlayer(player);
	}

	@Override
	public void removePlayer(final @NotNull Player player) {
		sidebar.removePlayer(player);
	}

	@Override
	public void close() {
		sidebar.close();
	}

	@Override
	public @NotNull String id() {
		return identifier;
	}

}
