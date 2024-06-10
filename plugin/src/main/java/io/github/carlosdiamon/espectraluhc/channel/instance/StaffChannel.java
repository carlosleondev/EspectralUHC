package io.github.carlosdiamon.espectraluhc.channel.instance;

import io.github.carlosdiamon.espectraluhc.channel.AbstractChannel;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class StaffChannel extends AbstractChannel {

	@Override
	public void send(final @NotNull Player player, final @NotNull Component message) {
		final var resolver = resolver(player, message);
		final var msg = messageHandler.replacing(player, "channel.staff", resolver);
		viewers().forEach(viewer -> viewer.sendMessage(msg));
		Bukkit.getConsoleSender().sendMessage(msg);
	}

	@Override
	public boolean hasPermission(final @NotNull Player player) {
		return PermissionHelper.hasPermission(player, "staff.chat");
	}

	@Override
	public @NotNull String name() {
		return "staff";
	}
}
