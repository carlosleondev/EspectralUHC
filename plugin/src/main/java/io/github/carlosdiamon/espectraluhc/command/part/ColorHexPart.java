package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import net.kyori.adventure.text.Component;
import team.unnamed.commandflow.CommandContext;
import team.unnamed.commandflow.annotated.part.PartFactory;
import team.unnamed.commandflow.exception.ArgumentParseException;
import team.unnamed.commandflow.part.ArgumentPart;
import team.unnamed.commandflow.part.CommandPart;
import team.unnamed.commandflow.stack.ArgumentStack;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.List;

public class ColorHexPart implements PartFactory {

	@Inject private ConfigHandler<TeamConfig> configHandler;

	@Override
	public CommandPart createPart(final String name, final List<? extends Annotation> modifiers) {
		return new ArgumentPart() {

			@Override
			public List<?> parseValue(
				final CommandContext commandContext,
				final ArgumentStack argumentStack,
				final CommandPart commandPart
			) throws ArgumentParseException {
				final var colors = configHandler.get().module().colors();
				final var colorName = argumentStack.next();

				if (colorName == null) {
					throw new ArgumentParseException(Component.translatable("command.error.color", Component.text("null")));
				}

				for (final var color : colors) {
					if (color.name().equals(colorName)) {
						return List.of(color);
					}
				}

				throw new ArgumentParseException(Component.translatable("command.error.color", Component.text(colorName)));
			}

			@Override
			public List<String> getSuggestions(
				final CommandContext commandContext,
				final ArgumentStack stack
			) {
				final var colors = configHandler.get().module().colors();
				final var colorName = stack.hasNext() ?
				                      stack.next() :
				                      null;
				if (colorName == null) {
					return colors.stream().map(ColorHex::name).toList();
				}

				return colors.stream()
					       .map(ColorHex::name)
					       .filter(named -> named.startsWith(colorName))
					       .toList();
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
