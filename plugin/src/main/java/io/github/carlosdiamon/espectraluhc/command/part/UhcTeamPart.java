package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import me.fixeddev.commandflow.CommandContext;
import me.fixeddev.commandflow.annotated.part.PartFactory;
import me.fixeddev.commandflow.exception.ArgumentParseException;
import me.fixeddev.commandflow.part.ArgumentPart;
import me.fixeddev.commandflow.part.CommandPart;
import me.fixeddev.commandflow.stack.ArgumentStack;
import net.kyori.adventure.text.Component;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;

public class UhcTeamPart
	implements PartFactory {

	private final UhcTeamStorage teamStorage;

	@Inject
	public UhcTeamPart(UhcTeamStorage teamStorage) {
		this.teamStorage = teamStorage;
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
					throw new ArgumentParseException(Component.translatable("team.error.unknown", Component.text(teamName)));
				}

				return Collections.singletonList(team);
			}

			@Override
			public List<String> getSuggestions(
				final CommandContext commandContext,
				final ArgumentStack stack
			) {
				final var name = (stack.hasNext()) ? stack.next() : null;
				final var teams = teamStorage.teams().stream().map(UhcTeam::name).toList();
				if (name == null || name.isEmpty()) {
					return teams;
				}
				return teams.stream().filter(team -> team.startsWith(name)).toList();
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
