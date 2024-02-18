package io.github.carlosdiamon.command.part;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import me.fixeddev.commandflow.CommandContext;
import me.fixeddev.commandflow.annotated.part.PartFactory;
import me.fixeddev.commandflow.exception.ArgumentParseException;
import me.fixeddev.commandflow.part.ArgumentPart;
import me.fixeddev.commandflow.part.CommandPart;
import me.fixeddev.commandflow.stack.ArgumentStack;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;

public class UhcPlayerPart
	implements PartFactory {

	private final UhcPlayerStorage storage;

	@Inject
	public UhcPlayerPart(final UhcPlayerStorage storage) {
		this.storage = storage;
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
				final var name = stack.next();

				final var player = Bukkit.getPlayerExact(name);

				if (player == null) {
					throw new ArgumentParseException(Component.translatable("player.error.offline"));
				}

				final var uhcPlayer = storage.getPlayer(player.getUniqueId());

				if (uhcPlayer == null) {
					throw new ArgumentParseException(Component.translatable("player.error.unknown"));
				}

				return Collections.singletonList(uhcPlayer);
			}

			@Override
			public List<String> getSuggestions(
				final CommandContext commandContext,
				final ArgumentStack stack
			) {
				final var name = stack.hasNext() ?
				                 stack.next() :
				                 null;

				if (name == null || Bukkit.getPlayerExact(name) != null) {
					return Collections.emptyList();
				}

				return Bukkit.getOnlinePlayers()
					       .stream()
					       .map(Player::getName)
					       .toList();
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
