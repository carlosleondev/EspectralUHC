package io.github.carlosdiamon.espectraluhc.channel.instance;

import io.github.carlosdiamon.espectraluhc.channel.AbstractChannel;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class SpectatorChannel extends AbstractChannel {

	@Inject private UhcPlayerStorage playerStorage;
	@Override
	public void send(final @NotNull Player player, final @NotNull Component message) {
		final var viewers = viewers();
		final var msg = messageHandler.replacing(player, "channel.spect", resolver(player, message));
		viewers.forEach(viewer -> viewer.sendMessage(msg));
	}

	@Override
	public @NotNull String name() {
		return "spectator";
	}

	@Override
	public boolean hasPermission(final @NotNull Player player) {
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());
		return uhcPlayer != null && !uhcPlayer.isLife() || PermissionHelper.hasPermission(player, "chat.bypass");
	}
}
