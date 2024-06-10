package io.github.carlosdiamon.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

import java.util.ArrayList;

public class TeamHelperImpl
	implements TeamHelper {

	@Inject private MessageHandler messageHandler;

	@Override
	public boolean checkOwner(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final UhcTeam team
	) {
		final var ownerId = team.owner();
		return ownerId != null && ownerId.equals(uhcPlayer.uniqueId());
	}

	@Override
	public boolean checkOwner(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		if (PermissionHelper.hasPermission(player, BYPASS_PERMISSION)) {
			return false;
		}

		return checkOwner(uhcPlayer, team);
	}

	@Override
	public void notifyTeam(
		@NotNull final String key,
		@NotNull final UhcTeam team,
		@Nullable final TagResolver resolver
	) {
		notifyTeam(key, team, resolver, false);
	}

	@Override
	public void notifyTeam(
		@NotNull final String key,
		@NotNull final UhcTeam team,
		@Nullable final TagResolver resolver,
		final boolean excludeOwner
	) {
		final var members = team.members();
		final var players = new ArrayList<Player>(members.size());
		final var ownerId = team.owner();
		final var ownerPly = ownerId != null ? Bukkit.getPlayer(ownerId) : null;

		if (ownerId != null && !excludeOwner) {
			players.add(ownerPly);
		}

		for (final var memberId : members) {
			if (memberId.equals(team.owner())) {
				continue;
			}

			final var player = Bukkit.getPlayer(memberId);

			if (player == null || !player.isOnline()) {
				continue;
			}

			players.add(player);
		}

		if (resolver == null) {
			messageHandler.send(players, key, DecorationType.INFO);
			return;
		}

		messageHandler.send(players, key, DecorationType.INFO, resolver);
	}
}
