package io.github.carlosdiamon.command.subcommand;

import io.github.carlosdiamon.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.teleport.ScatterManager;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.teleport.service.ScatterLocationService;
import io.github.carlosdiamon.world.UhcWorld;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.annotation.Command;
import me.fixeddev.commandflow.annotated.annotation.OptArg;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

@Command(names = "scatter", permission = "uhc.host.scatter")
public class ScatterCommand
	implements CommandClass {

	@Inject private TeamConfig teamConfig;
	@Inject private ScatterManager scatterManager;
	@Inject private TeamManager teamManager;
	@Inject private ScatterLocationService service;
	@Inject private UhcWorld uhcWorld;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private Logger logger;
	@Inject private MessageHandler messageHandler;
	@Inject private Uhc uhc;

	@Command(names = "")
	public void scatterPlayer(
		@Sender final Player sender,
		final UhcPlayer target,
		@OptArg World world
	) {
		if (uhc.stage() == Stage.LOBBY) {
			messageHandler.send(sender, "game.error.game-inactive", DecorationType.ERROR);
			return;
		}

		if (target.isLife()) {
			messageHandler.send(sender, "player.error.alive", DecorationType.ERROR);
			return;
		}

		if (world == null) {
			world = uhcWorld.world();
		}

		final var targetPlayer = target.player();

		if (targetPlayer == null) {
			logger.error("[scatter_command] {} is null", target.username());
			return;
		}

		final var resolver = TagResolver.resolver(
			ComponentArgument.resolve(target),
			ComponentArgument.resolveObject(target.username())
		);

		scatterManager.scatterPlayer(
				targetPlayer,
				world,
				service,
				(int) world.getWorldBorder()
					      .getSize() / 2)
			.thenAccept(player -> {
				player.setGameMode(GameMode.SURVIVAL);
				player.clearActivePotionEffects();
				player.getInventory()
					.clear();
				player.setHealth(Attribute.GENERIC_MAX_HEALTH.ordinal());
				player.setFoodLevel(20);
				player.setSaturation(20);
				if (!target.hasTeam()) {
					final var name = teamConfig.defaultTeamName()
						                 .replace("<player_name>", player.getName());
					final var team = teamManager.createEmptyTeam(name, true);
					team.addPlayer(target);
				}
				messageHandler.send(sender, "scatter.place.success", DecorationType.SUCCESS, resolver);
			});
	}
}
