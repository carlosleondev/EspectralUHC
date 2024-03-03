package io.github.carlosdiamon.espectraluhc.espectraluhc.team.inventory;

import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface TeamInventoryHandler {

	void openInventory(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull UhcTeam team
	);

	void createInventory(UhcTeam team);


}
