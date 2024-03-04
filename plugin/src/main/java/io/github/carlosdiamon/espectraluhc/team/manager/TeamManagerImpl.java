package io.github.carlosdiamon.espectraluhc.team.manager;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite.TeamInviteManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.TeamHelper;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.RandomUtil;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamImpl;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.regex.Pattern;

public class TeamManagerImpl
	implements TeamManager {

	@Inject private ConfigHandler<TeamConfig> configHandler;
	@Inject private TeamInviteManager teamInviteManager;
	@Inject private TeamInventoryHandler teamInventoryHandler;
	@Inject private MessageHandler messageHandler;
	@Inject private UhcTeamStorage storage;
	@Inject private TeamHelper teamHelper;
	@Inject private TeamConfigurationData setting;
	@Inject private Logger logger;
	@Inject private Uhc uhc;

	@Override
	public void createTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final String name,
		@Nullable ColorHex colorHex
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		if (!setting.createTeam() && !PermissionHelper.hasPermission(player, "host.bypass")) {
			messageHandler.send(player, "team.error.create-disabled", DecorationType.ERROR,
			                    ComponentArgument.resolveObject(player.name()));
			return;
		}

		final var config = configHandler.get().module();
		colorHex = colorHex == null ? RandomUtil.randomCollection(config.colors()) : colorHex;

		final var resolver = TagResolver.resolver(
			Placeholder.styling("team_color", colorHex.color()),
			ComponentArgument.resolveObject(name, player.name())
		);

		if (uhcPlayer.hasTeam()) {
			messageHandler.send(player, "team.error.already", DecorationType.ERROR, resolver);
			return;
		}

		final var regex = config.regex();

		if (!regex.isEmpty() && !Pattern.matches(regex, name)) {
			messageHandler.send(player, "team.error.invalid-name", DecorationType.ERROR, resolver);
			return;
		}

		var team = storage.getTeam(name);

		if (team != null) {
			messageHandler.send(player, "team.error.already-exists", DecorationType.ERROR,
				ComponentArgument.resolve(team), Placeholder.styling("team_color", team.colorKyori())
			);
		}

		team = new UhcTeamImpl(name, colorHex, RandomUtil.randomCollection(config.icons()), uhcPlayer);
		teamInventoryHandler.createInventory(team);
		teamInviteManager.register(team.uniqueId());
		storage.saveTeam(team);
		uhc.incrementAliveTeams();
		messageHandler.send(player, "team.create", DecorationType.SUCCESS, resolver);
		logger.info("[TeamManager] Team {} created by {}.", team, player.getName());
	}

	@Override
	public void createRiggedTeam(
		final @NotNull Player player,
		final @NotNull String name,
		final @NotNull ColorHex colorHex
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}
		final var icon = RandomUtil.randomCollection(configHandler.get().module().icons());
		final var team = createRiggedTeam(name, colorHex, icon, true);
		if (team != null) {
			messageHandler.send(player, "team.create", DecorationType.SUCCESS,
			                    TagResolver.resolver(
														ComponentArgument.resolveObject(name),
														Placeholder.styling("team_color", colorHex.color())
			                    )
			);
		} else {
			messageHandler.send(player, "team.error.already-exists", DecorationType.ERROR,
			                    ComponentArgument.resolveObject(name)
			);
		}
	}

	@Override
	public @Nullable UhcTeam createDefaultTeam(
		final @NotNull UhcPlayer uhcPlayer,
		final @NotNull Player player
	) {
		if (uhcPlayer.hasTeam()) {
			messageHandler.send(player, "team.error.already", DecorationType.ERROR,
			                    ComponentArgument.resolveObject(uhcPlayer.username())
			);
			return null;
		}

		final var config = configHandler.get().module();

		final var format = config.defaultTeamName();
		final var icon = RandomUtil.randomCollection(config.icons());
		final var color = RandomUtil.randomCollection(config.colors());
		final var team = createRiggedTeam(applyFormat(uhcPlayer.username(), format), color, icon, true);
		if (team != null) {
			team.captain(uhcPlayer);
			team.addPlayer(uhcPlayer);
			teamInviteManager.register(team.uniqueId());
			uhc.incrementAliveTeams();
		}
		return team;
	}

	private @NotNull String applyFormat(@NotNull final String name, @NotNull final String format) {
		return format.replace("{player_name}", name).replace("{number}", String.valueOf(storage.teams().size() + 1));
	}

	@Override
	public @Nullable UhcTeam createRiggedTeam(
		final @NotNull String name,
		final @NotNull ColorHex colorHex,
		final @NotNull String icon,
		final boolean save
	) {
		if (storage.getTeam(name) != null) {
			logger.error("[TeamManager] Rigged team {} already exists.", name);
			return null;
		}

		final var team = new UhcTeamImpl(name, colorHex, icon);
		teamInventoryHandler.createInventory(team);
		if (save) {
			storage.saveTeam(team);
			uhc.incrementAliveTeams();
		}
		logger.info("[TeamManager] Rigged team {} created.", team);
		return team;
	}

	@Override
	public void disbandTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		if (!uhcPlayer.hasTeam()) {
			messageHandler.send(player, "team.error.no-team", DecorationType.ERROR);
			return;
		}

		if (!teamHelper.checkOwner(uhcPlayer, team)) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(team.name(), player.name()),
			ComponentArgument.resolve(team),
			Placeholder.styling("team_color", team.colorKyori())
		);

		storage.removeTeam(team);
		teamInviteManager.remove(team.uniqueId());
		messageHandler.send(player, "team.delete", DecorationType.SUCCESS, resolver);
		logger.info("[TeamManager] Team {} disbanded by {}.", team, player.getName());


		uhc.decrementAliveTeams();
		for (final var member : team.members()) {
			member.teamId(null);
			final var reference = member.player();
			if (reference == null || !reference.isOnline()) {
				continue;
			}
			messageHandler.send(reference, "team.leave", DecorationType.ERROR, resolver);
		}
	}
}
