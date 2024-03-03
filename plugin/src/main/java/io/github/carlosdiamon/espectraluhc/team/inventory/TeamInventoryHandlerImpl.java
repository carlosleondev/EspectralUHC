package io.github.carlosdiamon.espectraluhc.team.inventory;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.TeamHelper;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.TeamConfigurationData;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class TeamInventoryHandlerImpl
	implements TeamInventoryHandler {

	@Inject private Formatter formatter;
	@Inject private MessageHandler messageHandler;
	@Inject private ConfigHandler<TeamConfig> config;
	@Inject private TeamHelper teamHelper;
	@Inject private TeamConfigurationData settings;
	@Inject private Uhc uhc;

	@Override
	public void openInventory(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() == Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(team.name());

		if (!settings.teamInventory()) {
			messageHandler.send(player, "team.error.inventory", DecorationType.INFO, resolver);
			return;
		}

		if (!(teamHelper.checkOwner(uhcPlayer, team))) {
			messageHandler.send(player, "team.error.no-same-team", DecorationType.ERROR, resolver);
			return;
		}

		final var inventory = team.inventory();

		if (inventory == null) {
			messageHandler.send(player, "team.error.inventory", DecorationType.ERROR, resolver);
		} else {
			player.openInventory(inventory);
		}
	}

	@Override
	public void createInventory(@NotNull final UhcTeam team) {
		final var conf = config.get().inventory();
		final var rows = Math.min(6, conf.rows());
		final var resolver = TagResolver.resolver(
			Placeholder.styling("team_color", team.colorKyori()),
			ComponentArgument.resolve(team)
		);
		final var inventory = Bukkit.getServer()
			       .createInventory(null, rows * 9, formatter.format(
				       conf.title(),
				       resolver
			       ));
		team.inventory(inventory);
	}
}
