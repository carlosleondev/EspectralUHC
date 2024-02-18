package io.github.carlosdiamon.command.part;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import me.fixeddev.commandflow.CommandContext;
import me.fixeddev.commandflow.annotated.part.PartFactory;
import me.fixeddev.commandflow.bukkit.BukkitCommandManager;
import me.fixeddev.commandflow.exception.ArgumentParseException;
import me.fixeddev.commandflow.part.ArgumentPart;
import me.fixeddev.commandflow.part.CommandPart;
import me.fixeddev.commandflow.stack.ArgumentStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;

public class UhcTeamPart
	implements PartFactory {

	private final UhcTeamStorage teamStorage;
	private final UhcPlayerStorage playerStorage;

	@Inject
	public UhcTeamPart(
		UhcTeamStorage teamStorage,
		UhcPlayerStorage playerStorage
	) {
		this.teamStorage = teamStorage;
		this.playerStorage = playerStorage;
	}

	@Override
	public CommandPart createPart(final String name, final List<? extends Annotation> modifiers) {
		return new ArgumentPart() {
			@Override
			public List<?> parseValue(
				final CommandContext context,
				final ArgumentStack stack,
				final CommandPart caller
			) throws ArgumentParseException {

				final var teamName = stack.next();

				if (teamName == null) {
					throw new ArgumentParseException(Component.translatable("command.error.invalid-args"));
				}

				final var team = teamStorage.getTeam(teamName);

				if (team == null) {
					throw new ArgumentParseException(Component.translatable("command.error.team-unknown"));
				}

				return Collections.singletonList(team);
			}

			@Override
			public List<String> getSuggestions(
				final CommandContext commandContext,
				final ArgumentStack stack
			) {
				return teamStorage.allTeams()
					       .stream()
					       .map(UhcTeam::name)
					       .toList();
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
