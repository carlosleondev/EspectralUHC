package io.github.carlosdiamon.espectraluhc.team.manager;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteManager;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.TeamHelper;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamImpl;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.LinkedList;
import java.util.Queue;
import java.util.regex.Pattern;

public class TeamManagerImpl implements TeamManager {

	@Inject private ConfigHandler<TeamConfig> configHandler;
	@Inject private TeamInviteManager teamInviteManager;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private MessageHandler messageHandler;
	@Inject private TeamConfigurationData setting;
	@Inject private TeamHelper teamHelper;
	@Inject private Formatter formatter;
	@Inject private Logger logger;
	@Inject private Uhc uhc;

	private final Queue<ColorHex> colors;
	private final Queue<String> icons;

	public TeamManagerImpl() {
		this.colors = new LinkedList<>();
		this.icons = new LinkedList<>();
	}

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

		final var config = configHandler.get();

		if (colorHex == null) {
			colorHex = randomColor();
		}

		final var resolver = TagResolver.resolver(
			Placeholder.styling("team_color", colorHex.kyori()),
			ComponentArgument.resolveObject(name, player.name())
		);

		if (uhcPlayer.hasTeam()) {
			messageHandler.send(player, "team.error.already", DecorationType.ERROR, resolver);
			return;
		}

		final var regex = config.module().regex();

		if (!regex.isEmpty() && !Pattern.matches(regex, name)) {
			messageHandler.send(player, "team.error.invalid-name", DecorationType.ERROR, resolver);
			return;
		}

		var team = teamStorage.getTeam(name);

		if (team != null) {
			messageHandler.send(player, "team.error.already-exists", DecorationType.ERROR,
			                    ComponentArgument.resolve(team),
													ComponentArgument.resolveObject(team.name()),
			                    Placeholder.styling("team_color", team.color().kyori())
			);
			return;
		}

		team = new UhcTeamImpl(uhcPlayer, name, randomIcon(), colorHex, createInventory(name, colorHex));
		teamInviteManager.register(team.uniqueId());
		teamStorage.saveTeam(team);
		uhc.incrementAliveTeams();
		messageHandler.send(player, "team.create", DecorationType.SUCCESS, resolver);
		logger.info("[TeamManager] Team {} created by {}.", team, player.getName());
	}

	@Override
	public void createRiggedTeam(
		@NotNull final Player player,
		@NotNull final String name,
		@NotNull final ColorHex colorHex
	) {
		if (uhc.stage() != Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-active", DecorationType.ERROR);
			return;
		}

		final var icon = randomIcon();
		final var team = createRiggedTeam(name, colorHex, icon, true);
		if (team != null) {
			messageHandler.send(player, "team.create", DecorationType.SUCCESS,
			                    TagResolver.resolver(
														ComponentArgument.resolveObject(name),
														Placeholder.styling("team_color", colorHex.kyori())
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
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player
	) {
		if (uhcPlayer.hasTeam()) {
			messageHandler.send(player, "team.error.already", DecorationType.ERROR,
			                    ComponentArgument.resolveObject(uhcPlayer.username())
			);
			return null;
		}

		final var config = configHandler.get().module();

		final var format = config.defaultTeamName();
		final var icon = randomIcon();
		final var color = randomColor();
		final var team = createRiggedTeam(applyFormat(uhcPlayer.username(), format), color, icon, true);
		if (team != null) {
			team.owner(uhcPlayer.uniqueId());
			team.addMember(uhcPlayer);
			uhcPlayer.teamId(team.uniqueId());
			teamInviteManager.register(team.uniqueId());
		}
		return team;
	}

	private @NotNull String applyFormat(@NotNull final String name, @NotNull final String format) {
		return format.replace("{player_name}", name).replace("{number}", String.valueOf(teamStorage.teams().size() + 1));
	}

	@Override
	public @Nullable UhcTeam createRiggedTeam(
		@NotNull final String name,
		@NotNull final ColorHex colorHex,
		@NotNull final String icon,
		final boolean save
	) {
		if (teamStorage.getTeam(name) != null) {
			logger.error("[TeamManager] Rigged team {} already exists.", name);
			return null;
		}

		final var team = new UhcTeamImpl(name, icon, colorHex, createInventory(name, colorHex));

		if (save) {
			teamStorage.saveTeam(team);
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

		if (teamHelper.checkOwner(uhcPlayer, player, team)) {
			messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			return;
		}

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolveObject(team.name(), player.name()),
			ComponentArgument.resolve(team),
			Placeholder.styling("team_color", team.color().kyori())
		);

		teamStorage.removeTeam(team);
		teamInviteManager.remove(team.uniqueId());
		messageHandler.send(player, "team.delete", DecorationType.SUCCESS, resolver);
		logger.info("[TeamManager] Team {} disbanded by {}.", team, player.getName());


		uhc.decrementAliveTeams();
		for (final var memberId : team.members()) {
			final var member = playerStorage.getPlayer(memberId);

			if (member == null) {
				continue;
			}

			member.teamId(null);
			final var reference = member.player();
			if (reference == null || !reference.isOnline()) {
				continue;
			}

			messageHandler.send(reference, "team.leave", DecorationType.ERROR, resolver);
		}
	}

	private ColorHex randomColor() {
		if (colors.isEmpty()) {
			final var listColors = configHandler.get().module().colors();
			colors.addAll(listColors);
		}

		return colors.poll();
	}

	public String randomIcon() {
		if (icons.isEmpty()) {
			final var listIcons = configHandler.get().module().icons();
			icons.addAll(listIcons);
		}

		return icons.poll();
	}

	@Override
	public @NotNull Inventory createInventory(
		@NotNull final String name,
		@NotNull final ColorHex color
	) {
		final var config = configHandler.get().inventory();

		final var resolver = TagResolver.builder()
			                     .tag("team_name", Tag.preProcessParsed(name))
			                     .tag("team_color", Tag.styling(color.kyori()))
			                     .build();
		final var title = formatter.format(config.title(), resolver);
		final var rows = Math.min(6, config.rows());
		return Bukkit.createInventory(null, rows * 9, title);
	}
}