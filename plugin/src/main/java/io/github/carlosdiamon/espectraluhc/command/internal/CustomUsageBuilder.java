package io.github.carlosdiamon.espectraluhc.command.internal;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import net.kyori.adventure.text.Component;
import team.unnamed.commandflow.CommandContext;
import team.unnamed.commandflow.annotated.annotation.ArgOrSub;
import team.unnamed.commandflow.part.PartsWrapper;
import team.unnamed.commandflow.usage.UsageBuilder;
import team.unnamed.inject.Inject;

import java.util.ArrayList;

public class CustomUsageBuilder
	implements UsageBuilder {

	@Inject private FileConfig config;
	@Inject private Formatter formatter;

	@Override
	public Component getUsage(final CommandContext commandContext) {
		final var command = commandContext.getCommand();
		final var prefix = config.key("command.usage");
		final var description = command.getDescription();
		final var labels = new ArrayList<String>(commandContext.getLabels().size());
		final var mainPart = command.getPart();

		if (mainPart instanceof PartsWrapper wrapper) {
			wrapper.getParts().forEach(part -> {
				final var clazz = part.getClass();
				labels.add(clazz.isAnnotationPresent(ArgOrSub.class) ? "(" + part.getName() + ")" : "<" + part.getName() + ">");
			});
		} else {
			labels.add("<" + mainPart.getName() + ">");
		}

		final var resolver = ComponentArgument.resolveObject(description, String.join(" ", labels));
		return formatter.format(prefix, resolver);
	}
}
