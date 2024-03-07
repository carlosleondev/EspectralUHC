package io.github.carlosdiamon.espectraluhc.channel;

import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;

public abstract class AbstractChannel implements Channel {

	@Inject protected MessageHandler messageHandler;

	@Override
	public @NotNull Collection<Player> viewers() {
		return Bukkit.getOnlinePlayers().stream()
			       .filter(this::hasPermission)
			       .collect(Collectors.toUnmodifiableList());
	}

	@Override
	public @NotNull Collection<Player> viewers(final @NotNull UUID uuid) {
		return Bukkit.getOnlinePlayers().stream()
			       .filter(player -> !player.getUniqueId().equals(uuid))
			       .filter(this::hasPermission)
			       .collect(Collectors.toUnmodifiableList());
	}

	public TagResolver resolver(
		@NotNull final Player player,
		@NotNull final Component message
	) {
		return TagResolver.builder()
			       .tag("author", Tag.selfClosingInserting(player.name()))
			       .tag("message", Tag.selfClosingInserting(message))
			       .build();
	}

}
