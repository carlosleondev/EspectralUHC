package io.github.carlosdiamon.espectraluhc.team.monitor;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.team.TeamHelper;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

import java.util.regex.Pattern;

public class TeamMonitorImpl
	implements TeamMonitor {

	@Inject private ConfigHandler<TeamConfig> configHandler;
	@Inject private MessageHandler messageHandler;
	@Inject private TeamHelper teamHelper;
	@Inject private Uhc uhc;

	@Override
	public void addPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}
		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(team.name(), player.name()),
			Placeholder.styling("team_color", team.color().kyori()),
			ComponentArgument.resolve(team)
		);

		if (uhcPlayer.hasTeam()) {
			messageHandler.send(player, "team.error.already", DecorationType.ERROR, resolver);
			return;
		}

		team.addMember(uhcPlayer);
		messageHandler.send(player, "team.join", DecorationType.SUCCESS, resolver);
		teamHelper.notifyTeam("team.joined", team, resolver, false);
	}

	@Override
	public void addPlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcPlayer target,
		@NotNull final UhcTeam team
	) {
		if (team.uniqueId().equals(target.uniqueId())) {
			messageHandler.send(player, "team.error.already", DecorationType.ERROR);
			return;
		}

		if (teamHelper.checkOwner(uhcPlayer, player, team)) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(target.username()),
			Placeholder.styling("team_color", team.color().kyori()),
			ComponentArgument.resolve(team)
		);

		team.addMember(target);
		messageHandler.send(player, "team.join", DecorationType.SUCCESS, resolver);
		teamHelper.notifyTeam("team.joined", team, resolver, false);
	}

	@Override
	public void promotePlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcPlayer target,
		@NotNull final Player playerTarget,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		if (teamHelper.checkOwner(uhcPlayer, player, team)) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(playerTarget.name()),
			Placeholder.styling("team_color", team.color().kyori()),
			ComponentArgument.resolve(team)
		);

		if (!team.uniqueId().equals(target.uniqueId())) {
			messageHandler.send(player, "team.error.no-same-team", DecorationType.ERROR,
			                    resolver
			);
			return;
		}

		if (target.uniqueId().equals(team.owner())) {
			messageHandler.send(player, "team.error.already-captain", DecorationType.ERROR, resolver);
			return;
		}

		team.owner(uhcPlayer.uniqueId());
		teamHelper.notifyTeam("team.promote", team, resolver);
	}

	@Override
	public void renameTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team,
		@NotNull final String name
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		if (!teamHelper.checkOwner(uhcPlayer, team)) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		final var config = configHandler.get().module();

		final var regex = config.regex();
		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(name),
			ComponentArgument.resolve(team)
		);

		if (!regex.isEmpty() && !Pattern.matches(regex, name)) {
			messageHandler.send(player, "team.error.invalid-name", DecorationType.ERROR, resolver);
			return;
		}

		team.name(name);
		teamHelper.notifyTeam("team.rename", team, resolver);
	}

	@Override
	public void recolorTeam(
		final @NotNull UhcPlayer uhcPlayer,
		final @NotNull Player player,
		final @NotNull UhcTeam team,
		final @NotNull ColorHex color
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		if (!teamHelper.checkOwner(uhcPlayer, team)) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		team.color(color);
		teamHelper.notifyTeam("team.recolor", team,
		                      TagResolver.resolver(
														ComponentArgument.resolveObject(color),
														ComponentArgument.resolve(team),
														Placeholder.styling("team_color", team.color().kyori())
		                      ));
	}

	@Override
	public void iconTeam(
		final @NotNull UhcPlayer uhcPlayer,
		final @NotNull Player player,
		final @NotNull UhcTeam team,
		final @NotNull String icon
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		if (!teamHelper.checkOwner(uhcPlayer, team)) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		team.icon(icon);
		teamHelper.notifyTeam("team.icon", team,
		                      TagResolver.resolver(
														ComponentArgument.resolveObject(icon),
			                      ComponentArgument.resolve(team),
			                      Placeholder.styling("team_color", team.color().kyori())
		                      ));
	}

	@Override
	public void leavePlayer(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(player.name()),
			Placeholder.styling("team_color", team.color().kyori()),
			ComponentArgument.resolve(team)
		);

		if (teamHelper.checkOwner(uhcPlayer, team)) {
			messageHandler.send(player, "team.error.captain-leave", DecorationType.ERROR, resolver);
			return;
		}

		if (team.owner() == null) {
			messageHandler.send(player, "team.error.rigged-action", DecorationType.ERROR, resolver);
			return;
		}

		team.removeMember(uhcPlayer);
		messageHandler.send(player, "team.leave", DecorationType.INFO, resolver);
		teamHelper.notifyTeam("team.left", team, resolver, false);
	}

	@Override
	public void kickPlayerToTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcPlayer uhcTarget,
		@NotNull final Player target,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "command.error.active-game", DecorationType.ERROR);
			return;
		}

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(team.name(), target.name(), player.name()),
			ComponentArgument.resolve(team),
			Placeholder.styling("team_color", team.color().kyori())
		);

		if (uhcPlayer.equals(uhcTarget)) {
			messageHandler.send(player, "command.error.no-self", DecorationType.ERROR);
			return;
		}

		if (teamHelper.checkOwner(uhcPlayer, player, team)) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		if (!team.uniqueId().equals(uhcTarget.teamId())) {
			messageHandler.send(player, "team.error.no-same-team", DecorationType.ERROR, resolver);
			return;
		}

		team.removeMember(uhcTarget);
		messageHandler.send(player, "team.kick", DecorationType.INFO, resolver);
		messageHandler.send(target, "team.kicked", DecorationType.INFO, resolver);
		teamHelper.notifyTeam("team.left", team, resolver);
	}
}
