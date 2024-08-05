package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import net.kyori.adventure.text.Component;
import team.unnamed.commandflow.CommandContext;
import team.unnamed.commandflow.annotated.part.PartFactory;
import team.unnamed.commandflow.exception.ArgumentParseException;
import team.unnamed.commandflow.part.ArgumentPart;
import team.unnamed.commandflow.part.CommandPart;
import team.unnamed.commandflow.stack.ArgumentStack;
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
	public CommandPart createPart(final String name, final List<? extends Annotation> list) {
		return new ArgumentPart() {

			@Override
			public List<?> parseValue(
				final CommandContext commandContext,
				final ArgumentStack argumentStack,
				final CommandPart commandPart
			) throws ArgumentParseException {

				final var teamName = argumentStack.next();

				if (teamName == null) {
					throw new ArgumentParseException(Component.translatable("command.error.invalid-args"));
				}

				final var team = teamStorage.getTeam(teamName);

				if (team == null) {
					throw new ArgumentParseException(Component.translatable(
						"team.error.unknown",
						Component.text(teamName)));
				}

				return Collections.singletonList(team);
			}

			@Override
			public List<String> getSuggestions(
				final CommandContext commandContext,
				final ArgumentStack stack
			) {
				final var name = (stack.hasNext()) ?
				                 stack.next() :
				                 null;
				final var teams = teamStorage.teams()
					                  .stream()
					                  .map(UhcTeam::name)
					                  .toList();
				if (name == null || name.isEmpty()) {
					return teams;
				}
				return teams.stream()
					       .filter(team -> team.startsWith(name))
					       .toList();
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
