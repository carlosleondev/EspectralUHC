package io.github.carlosdiamon.espectraluhc.espectraluhc.lobby;

import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public interface Lobby {

	@NotNull CompletableFuture<Location> build(@NotNull final World world);

	void destroy(@NotNull final World world);

	@Nullable Location spawnLocation();

}
