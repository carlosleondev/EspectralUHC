package io.github.carlosdiamon.espectraluhc.config;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@FunctionalInterface
public interface CustomItemProvider {

	@NotNull ItemStack build(@Nullable Player player);

}
