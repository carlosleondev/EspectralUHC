package io.github.carlosdiamon.team.inventory;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.uhc.setting.TeamSetting;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class TeamInventoryHandlerImpl
	implements TeamInventoryHandler {

	@Inject private Formatter formatter;
	@Inject private MessageHandler messageHandler;
	@Inject private ConfigHandler<TeamConfig> config;
	@Inject private TeamSetting settings;
	@Inject private Uhc uhc;

	@Override
	public void openInventory(
		@NotNull final Player player,
		@NotNull final UhcTeam team
	) {
		if (uhc.stage() == Stage.LOBBY) {
			messageHandler.send(player, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		final var resolver = ComponentArgument.resolveObject(team.name());

		if (!settings.teamInventory()
			     .value()) {
			messageHandler.send(player, "team.error.inventory", DecorationType.INFO, resolver);
			return;
		}
		if (!(player.hasPermission("uhc.team.bypass") && team.contains(player.getUniqueId()))) {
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
	public @NotNull Inventory createInventory(@NotNull final UhcTeam team) {
		final var conf = config.get()
			                 .inventory();
		final var rows = Math.min(6, conf.rows());
		final var resolver = TagResolver.resolver(
			Placeholder.styling("team_color", team.color()),
			ComponentArgument.resolve(team)
		);
		return Bukkit.getServer()
			       .createInventory(null, rows * 9, formatter.format(
				       conf.title(),
				       resolver
			       ));
	}
}
