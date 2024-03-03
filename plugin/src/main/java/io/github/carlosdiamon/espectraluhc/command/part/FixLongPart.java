package io.github.carlosdiamon.espectraluhc.command.part;

import me.fixeddev.commandflow.CommandContext;
import me.fixeddev.commandflow.annotated.part.PartFactory;
import me.fixeddev.commandflow.exception.ArgumentParseException;
import me.fixeddev.commandflow.part.ArgumentPart;
import me.fixeddev.commandflow.part.CommandPart;
import me.fixeddev.commandflow.stack.ArgumentStack;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;

public class FixLongPart
	implements PartFactory {

	@Override
	public CommandPart createPart(final String name, final List<? extends Annotation> modifiers) {
		// Range zzzz
		return new ArgumentPart() {
			@Override
			public List<?> parseValue(
				final CommandContext context,
				final ArgumentStack stack,
				final CommandPart caller
			) throws ArgumentParseException {
				return Collections.singletonList(stack.nextLong());
			}
			@Override
			public List<String> getSuggestions(
				final CommandContext commandContext,
				final ArgumentStack stack
			) {
				return Collections.emptyList();
			}

			@Override
			public String getName() {
				return name;
			}
		};

	}
}
