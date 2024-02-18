package io.github.carlosdiamon.command.internal;

import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import me.fixeddev.commandflow.CommandContext;
import me.fixeddev.commandflow.usage.UsageBuilder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import team.unnamed.inject.Inject;

public class CustomUsageBuilder
	implements UsageBuilder {

	@Inject private MessageHandler messageHandler;
	@Inject private Formatter formatter;
	@Override
	public Component getUsage(final CommandContext commandContext) {
		final var command = commandContext.getCommand();
		final var name = command.getName();
		final var prefix = messageHandler.get("command.usage");
		final var description = command.getDescription();
		final var labels = String.join(" ", commandContext.getLabels());
		final var component = command.getPart().getLineRepresentation();

		final var resolver = TagResolver.resolver(
			Placeholder.parsed("command", name),
			Placeholder.component("description", description != null ? description : Component.empty()),
			Placeholder.parsed("arguments", labels),
			Placeholder.component("line_representation", component != null ? component : Component.empty())
		);

		return formatter.format(prefix, resolver);
	}
}
