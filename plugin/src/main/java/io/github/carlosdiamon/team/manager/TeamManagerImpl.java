package io.github.carlosdiamon.team.manager;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteManager;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.team.UhcTeamImpl;
import io.github.carlosdiamon.team.invite.TeamInviteServiceImpl;
import io.github.carlosdiamon.uhc.setting.TeamSetting;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;

public class  TeamManagerImpl
	implements TeamManager {

	private final ConfigHandler<TeamConfig> configHandler;
	private final TeamInventoryHandler inventoryHandler;
	private final TeamInviteManager inviteManager;
	private final MessageHandler messageHandler;
	private final UhcTeamStorage storage;
	private final TeamSetting setting;
	private final Executor executor;
	private final Logger logger;
	private final Uhc uhc;

	private Queue<String> icons;
	private Queue<String> colors;

	@Inject
	public TeamManagerImpl(
		@NotNull final ConfigHandler<TeamConfig> configHandler,
		@NotNull final TeamInventoryHandler inventoryHandler,
		@NotNull final MessageHandler messageHandler,
		@NotNull final TeamInviteManager inviteManager,
		@NotNull final UhcTeamStorage storage,
		@NotNull final TeamSetting setting,
		@NotNull final Executor executor,
		@NotNull final Logger logger,
		@NotNull final Uhc uhc
		) {
		this.storage = storage;
		this.inventoryHandler = inventoryHandler;
		this.messageHandler = messageHandler;
		this.logger = logger;
		this.configHandler = configHandler;
		this.inviteManager = inviteManager;
		this.executor = executor;
		this.setting = setting;
		this.uhc = uhc;

		this.icons = configHandler.get()
			             .shuffleIcons();
		this.colors = configHandler.get()
			              .shuffleColors();
	}

	private void addInviteService(@NotNull final UhcTeam team) {
		final var teamId = team.uniqueId();
		inviteManager.register(teamId, new TeamInviteServiceImpl(teamId, executor, messageHandler));
	}

	private void removeInviteService(@NotNull final UhcTeam team) {
		final var teamId = team.uniqueId();
		inviteManager.remove(teamId);
	}

	@Override
	public void createTeam(
		@NotNull final UhcPlayer reference,
		@NotNull final Player player,
		@NotNull final String name
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		final var pattern = Pattern.compile(regex());

		final var nameArgument = ComponentArgument.resolveObject(name);
		if (!setting.createTeam().value() && player.hasPermission("uhc.team.bypass")) {
			messageHandler.send(
				player,
				"team.error.create-disabled",
				DecorationType.ERROR,
				nameArgument
			);
			return;
		}

		if (reference.hasTeam()) {
			messageHandler.send(
				player,
				"team.error.already",
				DecorationType.ERROR,
				ComponentArgument.resolveObject(player.name())
			);
			return;
		}

		if (!pattern.matcher(name)
			     .matches()) {
			messageHandler.send(
				player,
				"team.error.invalid-name",
				DecorationType.ERROR,
				nameArgument
			);
			return;
		}

		var team = storage.getTeam(name);

		if (team != null) {
			messageHandler.send(
				player,
				"team.error.already-exists",
				DecorationType.ERROR,
				nameArgument,
				ComponentArgument.resolve(team),
				Placeholder.styling("team_color", team.color())
			);
			return;
		}

		team = new UhcTeamImpl(name, color(), icon(), reference);

		storage.saveTeam(team);

		messageHandler.send(
			player,
			"team.create",
			DecorationType.SUCCESS,
			nameArgument,
			ComponentArgument.resolve(team),
			Placeholder.styling("team_color", team.color())
		);
		addInviteService(team);
		team.inventory(inventoryHandler.createInventory(team));
		logger.info("[TeamManager] Team {} created by {} {TeamId = {}}", name, player.getName(), team.uniqueId());
	}

	@Override
	public UhcTeam createEmptyTeam(
		final @NotNull String name,
		final boolean random
	) {
		if (storage.getTeam(name) != null) {
			logger.error("[TeamManager] Team {} already exists, no create", name);
			return null;
		}

		final var team = (random) ? new UhcTeamImpl(name, color(), icon(), null) : new UhcTeamImpl(name);
		logger.info("[TamManager] Empty Team {} created {TeamId = {}}", name, team.uniqueId());
		storage.saveTeam(team);
		team.inventory(inventoryHandler.createInventory(team));

		return team;
	}

	@Override
	public void deleteTeam(
		final @NotNull UhcPlayer reference,
		final @NotNull Player player,
		final @Nullable UhcTeam team
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}
		if (team == null) {
			messageHandler.send(
				player,
				"team.error.unknown",
				DecorationType.ERROR
			);
			return;
		}

		if (!Objects.equals(team.captain(), reference)) {
			messageHandler.send(
				player,
				"command.error.no-permission",
				DecorationType.ERROR
			);
			return;
		}

		for (final var member : team.members()) {
			member.teamId(null);
			final var ply = member.player();
			if (ply == null || !ply.isOnline()) {
				continue;
			}
			messageHandler.send(
				ply,
				"team.delete",
				DecorationType.SUCCESS,
				ComponentArgument.resolve(team),
				Placeholder.styling("team_color", team.color())
			);
		}

		removeInviteService(team);
		storage.deleteTeam(team);

		logger.info(
			"[TeamManager] Team {} deleted by {} {TeamId = {}}",
			team.name(),
			player.getName(),
			team.uniqueId());
	}

	@Override
	public void forceDeleteTeam(final @NotNull UhcTeam team) {
		removeInviteService(team);
		storage.deleteTeam(team);
		logger.info("[TeamManager] Team {} deleted {TeamId = {}}", team.name(), team.uniqueId());
	}

	private @NotNull String regex() {
		final var regex = configHandler.get()
			                  .regex();
		return regex.isEmpty() ?
		       "^[a-zA-Z0-9_]{3,16}$" :
		       regex;
	}

	private String icon() {
		if (icons.isEmpty()) {
			icons = configHandler.get()
				        .shuffleIcons();
		}

		return icons.poll();
	}

	private String color() {
		if (colors.isEmpty()) {
			colors = configHandler.get()
				         .shuffleColors();
		}

		return colors.poll();
	}

}
