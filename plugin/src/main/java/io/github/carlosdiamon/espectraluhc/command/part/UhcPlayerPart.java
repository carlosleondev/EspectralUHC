package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import team.unnamed.commandflow.CommandContext;
import team.unnamed.commandflow.annotated.part.PartFactory;
import team.unnamed.commandflow.exception.ArgumentParseException;
import team.unnamed.commandflow.part.ArgumentPart;
import team.unnamed.commandflow.part.CommandPart;
import team.unnamed.commandflow.stack.ArgumentStack;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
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
				final CommandContext commandContext,
				final ArgumentStack argumentStack,
				final CommandPart commandPart
			) throws ArgumentParseException {
				final var name = argumentStack.next();

				final var player = Bukkit.getPlayerExact(name);

				if (player == null) {
					throw new ArgumentParseException(Component.translatable("player.error.offline", Component.text(name)));
				}

				final var uhcPlayer = storage.getPlayer(player.getUniqueId());

				if (uhcPlayer == null) {
					throw new ArgumentParseException(Component.translatable("player.error.unknown", player.name()));
				}

				return Collections.singletonList(uhcPlayer);
			}

			@Override
			public List<String> getSuggestions(
				final CommandContext commandContext,
				final ArgumentStack stack
			) {
				final var name = stack.next();

				if (name.isEmpty()) {
					return Bukkit.getOnlinePlayers()
						       .stream()
						       .map(Player::getName)
						       .toList();
				} else if (Bukkit.getPlayerExact(name) != null){
					return Collections.emptyList();
				} else {
					final var names = new ArrayList<String>(Bukkit.getOnlinePlayers().size());
					for (final var player : Bukkit.matchPlayer(name)) {
						names.add(player.getName());
					}

					return names;
				}

			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
