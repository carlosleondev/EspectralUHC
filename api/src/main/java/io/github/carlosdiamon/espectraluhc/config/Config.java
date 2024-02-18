package io.github.carlosdiamon.espectraluhc.config;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.loader.ConfigurationLoader;

import java.util.concurrent.CompletableFuture;

public interface Config {

	public @NotNull CompletableFuture<Boolean> reload();

	public @NotNull ConfigurationLoader<? extends ConfigurationNode> loader();

}
