package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import team.unnamed.commandflow.CommandContext;
import team.unnamed.commandflow.annotated.part.PartFactory;
import team.unnamed.commandflow.exception.ArgumentParseException;
import team.unnamed.commandflow.part.CommandPart;
import team.unnamed.commandflow.stack.ArgumentStack;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.List;

import static team.unnamed.commandflow.bukkit.BukkitCommonConstants.SENDER_NAMESPACE;

public class UhcPlayerSenderPart
	implements PartFactory {

	public static final String UHC_PLAYER_KEY = "uhc_player";

	private final UhcPlayerStorage storage;

	@Inject
	public UhcPlayerSenderPart(final UhcPlayerStorage storage) {
		this.storage = storage;
	}

	@Override
	public CommandPart createPart(final String name, final List<? extends Annotation> modifiers) {
		return new CommandPart() {

			@Override
			public String getName() {
				return name;
			}

			@Override
			public void parse(
				final CommandContext commandContext,
				final ArgumentStack argumentStack,
				@Nullable final CommandPart commandPart
			) throws ArgumentParseException {
				final var sender = commandContext.getObject(
					CommandSender.class,
					SENDER_NAMESPACE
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

				commandContext.setValue(this, uhcPlayer);
				commandContext.setObject(UhcPlayer.class, UHC_PLAYER_KEY, uhcPlayer);
			}
		};
	}
}
