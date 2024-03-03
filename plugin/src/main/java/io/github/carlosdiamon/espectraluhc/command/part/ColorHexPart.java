package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.config.TeamConfig;
import me.fixeddev.commandflow.CommandContext;
import me.fixeddev.commandflow.annotated.part.PartFactory;
import me.fixeddev.commandflow.exception.ArgumentParseException;
import me.fixeddev.commandflow.part.ArgumentPart;
import me.fixeddev.commandflow.part.CommandPart;
import me.fixeddev.commandflow.stack.ArgumentStack;
import net.kyori.adventure.text.Component;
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
				final CommandContext context,
				final ArgumentStack stack,
				final CommandPart caller
			) throws ArgumentParseException {
				final var colors = configHandler.get().module().colors();
				final var colorName = stack.next();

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
				} else {
					return colors.stream()
						.map(ColorHex::name)
						.filter(named -> named.startsWith(colorName))
						.toList();
				}
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
