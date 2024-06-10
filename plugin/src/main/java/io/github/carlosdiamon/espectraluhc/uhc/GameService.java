package io.github.carlosdiamon.espectraluhc.uhc;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.event.DeathTeamEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Singleton
public class GameService {

	@Inject private Uhc uhc;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private Executor executor;

	/**
	 * Clear players disconnected from the start of the game.
	 * @return remaining teams
	 */
	public CompletableFuture<Collection<UhcTeam>> clearPlayersForScatter() {
		return CompletableFuture.supplyAsync(() -> {
			for (final var uhcPlayer : playerStorage.players()) {

				if (!uhcPlayer.isOnline()) { // It would be rare for this to happen
					playerStorage.removePlayer(uhcPlayer);
					verifyDeadPlayer(uhcPlayer, true); // Remove team if necessary
					continue;
				}

				if (!uhcPlayer.hasTeam()) {
					verifyDeadPlayer(uhcPlayer, true);
				}

			}
			return teamStorage.teams();
		}, executor);
	}

	public List<Player> getPlayerNoTeam() {
		return playerStorage.playersWithoutTeam().stream()
			       .map(UhcPlayer::player)
			       .filter(Objects::nonNull)
			       .toList();
	}

	/**
	 * Remove player from his team and check if the team is still alive.
	 * @param uhcPlayer reference to the player to be deleted
	 * @param remove delete team (if deleted the death of the team will not be announced)
	 */
	public void verifyDeadPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		final boolean remove
	) {
		uhcPlayer.life(false);

		final var team = teamStorage.getTeam(uhcPlayer.teamId());

		if (team == null) {
			return;
		}

		final var aliveMembers = team.members().stream()
			                         .map(playerStorage::getPlayer)
			                         .filter(Objects::nonNull)
			                         .filter(UhcPlayer::isLife)
			                         .count();
		if (aliveMembers != 0) {
			return;
		}

		if (remove) {
			teamStorage.removeTeam(team);
		} else {
			team.life(false);
			Bukkit.getPluginManager().callEvent(new DeathTeamEvent(team));
		}
		uhc.decrementAliveTeams();
	}
}
