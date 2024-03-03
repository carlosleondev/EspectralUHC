package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.ComponentUtil;
import me.fixeddev.commandflow.CommandContext;
import me.fixeddev.commandflow.annotated.part.PartFactory;
import me.fixeddev.commandflow.bukkit.BukkitCommandManager;
import me.fixeddev.commandflow.exception.ArgumentParseException;
import me.fixeddev.commandflow.part.CommandPart;
import me.fixeddev.commandflow.stack.ArgumentStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.List;


public class UhcTeamSenderPart implements PartFactory {

	private final UhcTeamStorage teamStorage;
	private final UhcPlayerStorage playerStorage;

	@Inject
	public UhcTeamSenderPart(
		final UhcPlayerStorage playerStorage,
		final UhcTeamStorage teamStorage
	) {
		this.playerStorage = playerStorage;
		this.teamStorage = teamStorage;
	}

	@Override
	public CommandPart createPart(final String name, final List<? extends Annotation> modifiers) {
		return new CommandPart() {
			@Override
			public void parse(
				final CommandContext context,
				final ArgumentStack stack,
				@Nullable final CommandPart caller
			) throws ArgumentParseException {
				final var sender = context.getObject(
					CommandSender.class,
					BukkitCommandManager.SENDER_NAMESPACE
				);

				if (!(sender instanceof Player player)) {
					throw new ArgumentParseException(Component.translatable("command.error.only-player"));
				}

				final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

				if (uhcPlayer == null) {
					throw new ArgumentParseException(Component.translatable("player.error.unknown", player.name()));
				}

				final var teamId = uhcPlayer.teamId();

				if (teamId == null) {
					throw new ArgumentParseException(Component.translatable("team.error.no-team"));
				}

				final var team = teamStorage.getTeam(teamId);

				if (team == null) {
					throw new ArgumentParseException(Component.translatable("team.error.unknown", ComponentUtil.parserObject(teamId)));
				}

				context.setValue(this, team);
			}

			@Override
			public String getName() {
				return name;
			}

		};
	}
}
