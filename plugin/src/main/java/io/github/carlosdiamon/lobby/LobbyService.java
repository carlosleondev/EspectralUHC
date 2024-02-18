package io.github.carlosdiamon.lobby;

import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@Singleton
public class LobbyService {

	private final List<UUID> players;
	private final Team TEAM_COLOR;
	private final MessageHandler messageHandler;

	@Inject
	public LobbyService(final MessageHandler messageHandler) {
		TEAM_COLOR = Bukkit.getScoreboardManager()
			             .getMainScoreboard()
			             .registerNewTeam("COLOR_B");
		TEAM_COLOR.color(NamedTextColor.BLUE);
		TEAM_COLOR.setAllowFriendlyFire(true);

		this.messageHandler = messageHandler;
		this.players = new LinkedList<>();
	}

	public void addRider(@NotNull final Player player) {
		if (!player.hasPermission("uhc.lobby.ride")) {
			messageHandler.send(player, "command.error.no-permission");
			return;
		}
		players.add(player.getUniqueId());
	}

	public void toggleRider(@NotNull final Player player) {
		if (players.contains(player.getUniqueId())) {
			removeRider(player);
		} else {
			addRider(player);
		}
	}

	public void removeRider(@NotNull final Player player) {
		players.remove(player.getUniqueId());
	}

	public void addGlowing(@NotNull final Player player) {
		if (!player.hasPermission("uhc.lobby.glint")) {
			messageHandler.send(player, "command.error.no-permission");
			return;
		}
		TEAM_COLOR.addPlayer(player);
		player.setGlowing(true);
	}

	public void toggleGlint(@NotNull final Player player) {
		if (TEAM_COLOR.hasEntry(player.getName())) {
			removeGlowing(player);
		} else {
			addGlowing(player);
		}
	}

	public void removeGlowing(@NotNull final Player player) {
		TEAM_COLOR.removePlayer(player);
		player.setGlowing(false);
	}

	public void removeAllGlowing() {
		TEAM_COLOR.removeEntries((TEAM_COLOR.getEntries()));
	}

	public List<UUID> players() {
		return players;
	}
}
