package io.github.carlosdiamon.espectraluhc.channel;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.UUID;

public interface Channel {
	void send(
		@NotNull final Player player,
		@NotNull final Component message
	);

	default boolean hasPermission(@NotNull final Player player) {
		return true;
	}

	@NotNull Collection<Player> viewers();

	@NotNull Collection<Player> viewers(@NotNull final UUID uuid);

	@NotNull String name();

}
