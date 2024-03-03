package io.github.carlosdiamon.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.TeamHelper;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

import java.util.ArrayList;

public class TeamHelperImpl
	implements TeamHelper {

	@Inject private MessageHandler messageHandler;
	@Override
	public boolean checkOwner(final @NotNull UhcPlayer player, final @NotNull UhcTeam team) {
		final var reference = player.player();

		if (reference == null) {
			return false;
		}

		if (PermissionHelper.hasPermission(reference, BYPASS_PERMISSION)) {
			return true;
		}

		final var captain = team.captain();
		return !(captain == null || !captain.uniqueId().equals(player.uniqueId()));
	}

	@Override
	public boolean checkMember(final @NotNull UhcPlayer player, final @NotNull UhcTeam team) {
		final var reference = player.player();

		if (reference == null) {
			return false;
		}

		if (PermissionHelper.hasPermission(reference, BYPASS_PERMISSION)) {
			return true;
		}

		return team.contains(player);
	}

	@Override
	public void notifyTeam(
		final @NotNull String key,
		final @NotNull UhcTeam team,
		final @Nullable TagResolver resolver,
		final boolean excludeOwner
	) {
		final var members = team.members();
		final var players = new ArrayList<Player>(members.size());

		for (final UhcPlayer member : members) {
			final var player = member.player();

			if (player == null || !player.isOnline()) {
				continue;
			}

			if (excludeOwner && player.getUniqueId().equals(team.captain().uniqueId())) {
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
