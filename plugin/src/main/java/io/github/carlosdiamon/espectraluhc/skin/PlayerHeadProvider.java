package io.github.carlosdiamon.espectraluhc.skin;

import io.github.carlosdiamon.espectraluhc.espectraluhc.skin.SkinStorage;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class PlayerHeadProvider {

	@Inject private SkinStorage skinStorage;

	public @NotNull ItemStack playerHeadItem(@NotNull final Player player) {
		final var profile = skinStorage.getPlayerProfile(player);
		final var item = new ItemStack(Material.PLAYER_HEAD);
		final var skull = (Skull) item.getItemMeta();
		skull.setPlayerProfile(profile);
		skull.update();
		return item;
	}

	public void setBlockHead(@NotNull final Player player, @NotNull final Block block) {
		block.setType(Material.PLAYER_HEAD);
		final var skull = (Skull) block.getState();
		final var profile = skinStorage.getPlayerProfile(player);
		skull.setPlayerProfile(profile);
		skull.update();
	}

}
