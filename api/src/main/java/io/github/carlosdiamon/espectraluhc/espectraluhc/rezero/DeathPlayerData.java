package io.github.carlosdiamon.espectraluhc.espectraluhc.rezero;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record DeathPlayerData(
	UUID teamId,
	ItemStack[] items,
	ItemStack[] armor,
	int level,
	Location location
) {

	public void restore(@NotNull final Player player) {
		player.getInventory().setContents(items);
		player.getInventory().setArmorContents(armor);
		player.setLevel(level);
	}

}
