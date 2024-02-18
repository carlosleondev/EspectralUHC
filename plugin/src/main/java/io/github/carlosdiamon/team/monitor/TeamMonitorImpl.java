package io.github.carlosdiamon.team.monitor;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.monitor.TeamMonitor;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

import java.util.Objects;
import java.util.stream.Collectors;

public class TeamMonitorImpl
	implements TeamMonitor {

	@Inject private MessageHandler messageHandler;
	@Inject private Uhc uhc;


	@Override
	public void addPlayer(
		@NotNull final UhcPlayer target,
		@NotNull final Player playerTarget,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(playerTarget, "command.error.game-active", DecorationType.ERROR);
			return;
		}
		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(playerTarget.name()),
			Placeholder.styling("team_color", team.color()),
			ComponentArgument.resolve(team)
		);

		if (target.hasTeam()) {
			messageHandler.send(
				playerTarget,
				"team.error.already",
				DecorationType.ERROR,
				resolver
			);
			return;
		}

		if (Objects.equals(team.captain(), target)) {
			messageHandler.send(playerTarget, "command.error.no-self", DecorationType.ERROR,
			                    resolver
			);
			return;
		}

		final var player = (team.captain() != null) ? team.captain().player() : null;

		team.addPlayer(target);
		notifyTeam(team, player, "team.join", "team.joined", DecorationType.SUCCESS, resolver);
	}

	@Override
	public void promotePlayer(
		@NotNull final UhcPlayer reference,
		@NotNull final Player playerReference,
		@NotNull final UhcPlayer target,
		@NotNull final Player playerTarget,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(playerReference, "game.error.game-active", DecorationType.ERROR);
			return;
		}
		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(playerTarget.name()),
			Placeholder.styling("team_color", team.color()),
			ComponentArgument.resolve(team)
		);

		if (reference.equals(team.captain())) {
			messageHandler.send(playerReference, "team.error.already-captain", DecorationType.ERROR,
			                    resolver
			);
			return;
		}

		if (!target.hasTeam() || !Objects.equals(reference.teamId(), target.teamId())) {
			messageHandler.send(playerReference, "team.error.no-same", DecorationType.ERROR,
			                    resolver
			);
			return;
		}


		team.captain(reference);
		final var members = team.members()
			                    .stream()
			                    .map(UhcPlayer::player)
			                    .collect(Collectors.toSet());
		messageHandler.send(members, "team.promote", DecorationType.INFO, resolver);
	}

	@Override
	public void leavePlayer(
		final @NotNull UhcPlayer reference,
		final @NotNull Player playerReference,
		final @NotNull UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(playerReference, "command.error.active-game", DecorationType.ERROR);
			return;
		}
		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(playerReference.name()),
			Placeholder.styling("team_color", team.color()),
			ComponentArgument.resolve(team)
		);

		if (Objects.equals(team.captain(), reference)) {
			messageHandler.send(playerReference, "team.error.captain-leave", DecorationType.ERROR,
			                    resolver
			);
			return;
		}

		notifyTeam(team, team.captain().player(), "team.left", "team.leave", DecorationType.INFO,
		           resolver
		);
		team.removePlayer(reference);
	}

	@Override
	public void kickPlayerToTeam(
		@NotNull final UhcPlayer reference,
		@NotNull final Player playerReference,
		@NotNull final UhcPlayer target,
		@NotNull final Player playerTarget,
		@NotNull final UhcTeam team
	) {
		final boolean bypass = playerReference.hasPermission("uhc.team.bypass");
		if (uhc.stage() != Stage.LOBBY && !bypass) {
			messageHandler.send(playerReference, "command.error.active-game", DecorationType.ERROR);
			return;
		}
		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(playerTarget.name(), playerReference.name()),
			ComponentArgument.resolve(team),
			Placeholder.styling("team_color", team.color())
		);

		if (reference.equals(target)) {
			messageHandler.send(playerReference, "command.error.no-self", DecorationType.ERROR);
			return;
		}

		if (!Objects.equals(team.captain(), reference) || bypass) {
			messageHandler.send(playerReference, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		if (!target.hasTeam() || !Objects.equals(reference.teamId(), target.teamId())) {
			messageHandler.send(playerReference, "team.error.no-same", DecorationType.ERROR,
			                    resolver
			);
			return;
		}


		team.removePlayer(target);
		messageHandler.send(playerTarget, "team.kick", DecorationType.INFO, resolver);
		notifyTeam(team, playerTarget, "team.left", "team.leave", DecorationType.INFO, resolver);
	}

	private void notifyTeam(
		@NotNull final UhcTeam team,
		@Nullable final Player target,
		@NotNull final String teamKey,
		@NotNull final String targetKey,
		@NotNull final DecorationType type,
		@NotNull final TagResolver resolver
	) {
		if (target != null) {
			messageHandler.send(target, targetKey, type, resolver);
		}

		final var members = team.members()
			                    .stream()
			                    .map(UhcPlayer::player)
			                    .filter(ply -> ply != null && !ply.equals(target))
			                    .collect(Collectors.toSet());

		messageHandler.send(members, teamKey, type, resolver);
	}
}
