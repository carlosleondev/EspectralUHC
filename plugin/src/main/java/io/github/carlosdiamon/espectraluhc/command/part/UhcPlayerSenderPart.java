package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import me.fixeddev.commandflow.CommandContext;
import me.fixeddev.commandflow.annotated.part.PartFactory;
import me.fixeddev.commandflow.bukkit.BukkitCommandManager;
import me.fixeddev.commandflow.exception.ArgumentParseException;
import me.fixeddev.commandflow.part.CommandPart;
import me.fixeddev.commandflow.stack.ArgumentStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.List;

public class UhcPlayerSenderPart
	implements PartFactory {

	private final UhcPlayerStorage storage;

	@Inject
	public UhcPlayerSenderPart(final UhcPlayerStorage storage) {
		this.storage = storage;
	}

	@Override
	public CommandPart createPart(final String name, final List<? extends Annotation> modifiers) {
		return new CommandPart() {
			@Override
			public void parse(
				final CommandContext context,
				final ArgumentStack stack,
				@Nullable final CommandPart caller
			) throws ArgumentParseException {
				final var sender = context.getObject(
					CommandSender.class,
					BukkitCommandManager.SENDER_NAMESPACE
				);

				if (sender == null) {
					throw new ArgumentParseException(Component.translatable("player.error.offline"));
				}

				if (!(sender instanceof Player player)) {
					throw new ArgumentParseException(Component.translatable("command.error.only-player"));
				}

				final var uhcPlayer = storage.getPlayer(player.getUniqueId());

				if (uhcPlayer == null) {
					throw new ArgumentParseException(Component.translatable("player.error.unknown", player.name()));
				}

				context.setValue(this, uhcPlayer);
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
