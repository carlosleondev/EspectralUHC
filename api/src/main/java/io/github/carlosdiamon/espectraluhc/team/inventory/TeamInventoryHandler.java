package io.github.carlosdiamon.espectraluhc.team.inventory;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

public interface TeamInventoryHandler {

	void openInventory(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull UhcTeam team
	);

	void createInventory(UhcTeam team);


}
