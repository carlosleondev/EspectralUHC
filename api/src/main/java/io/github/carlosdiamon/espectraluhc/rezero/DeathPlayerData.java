package io.github.carlosdiamon.espectraluhc.rezero;

import io.github.carlosdiamon.espectraluhc.util.TeleportUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public record DeathPlayerData(
	UUID uniqueId,
	ItemStack[] items,
	ItemStack[] armor,
	int level,
	Location location
) {

	public boolean revive() {
		final var player = Bukkit.getPlayer(uniqueId);
		if (player == null || !player.isOnline()) {
			return false;
		}
		TeleportUtil.teleportPlayer(player, location);
		player.getInventory().setArmorContents(armor);
		player.getInventory().setContents(items);
		player.setGameMode(GameMode.SURVIVAL);
		player.setLevel(level);
		player.setHealth(Attribute.GENERIC_MAX_HEALTH.ordinal());
		player.setFoodLevel(20);
		return true;
	}

}
