package io.github.carlosdiamon.espectraluhc.team.manager;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface TeamManager {

	void createTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final String name,
		@Nullable ColorHex colorHex
	);

	void createRiggedTeam(
		@NotNull final Player player,
		@NotNull final String name,
		@NotNull final ColorHex colorHex
	);

	@Nullable UhcTeam createDefaultTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player
	);

	@Nullable UhcTeam createRiggedTeam(
		@NotNull final String name,
		@NotNull final ColorHex colorHex,
		@NotNull final String icon,
		final boolean save
	);

	void disbandTeam(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	);

	@NotNull Inventory createInventory(
		@NotNull final String name,
		@NotNull final ColorHex color
	);

}
