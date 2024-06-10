package io.github.carlosdiamon.espectraluhc.rezero;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public record DeathPlayerData(
	@Nullable UUID teamId,
	@Nullable ItemStack @NotNull [] items,
	@Nullable ItemStack @NotNull [] armor,
	int level,
	@NotNull Location location
) {

	public void restore(@NotNull final Player player) {
		player.getInventory().setContents(items);
		player.getInventory().setArmorContents(armor);
		player.setLevel(level);
	}

}
