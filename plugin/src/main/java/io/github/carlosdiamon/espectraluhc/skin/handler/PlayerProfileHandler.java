package io.github.carlosdiamon.espectraluhc.skin.handler;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.github.carlosdiamon.espectraluhc.skin.MinecraftRequest;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Singleton
public class PlayerProfileHandler {

	private final Map<UUID, PlayerProfile> cache;

	@Inject private SkinRestorerHandler restorerHandler;
	@Inject private MinecraftRequest minecraftRequest;
	@Inject private Logger logger;
	private final Executor executor;

	public PlayerProfileHandler() {
		this.cache = new ConcurrentHashMap<>();
		this.executor = Executors.newSingleThreadExecutor();
	}

	public CompletableFuture<PlayerProfile> getFetchProfile(
		@NotNull final UUID uniqueId,
		@NotNull final String name
	) {
		var texture = cache.get(uniqueId);

		if (texture != null) {
			return CompletableFuture.completedFuture(texture);
		}

		return getPlayerProfile(uniqueId, name);
	}

	public CompletableFuture<PlayerProfile> getPlayerProfile(
		@NotNull final UUID uniqueId,
		@Nullable final String name
	) {
		return getTexture(uniqueId, name).thenCompose(texture -> {
			final var profile = createPlayerProfile(uniqueId, texture);
			cache.put(uniqueId, profile);
			return CompletableFuture.completedFuture(profile);
		}).exceptionally(ex -> {
			logger.error("[PlayerProfileHandler] Error creating player profile for {} - {}", uniqueId, name);
			return Bukkit.createProfile(uniqueId);
		});
	}

	public CompletableFuture<String> getTexture(
		@NotNull final UUID uniqueId,
		@Nullable final String name
	) {
		return CompletableFuture.supplyAsync(() -> {
			final var restorerOptional = restorerHandler.getSkinByStorage(uniqueId);
			return restorerOptional.orElseGet(() -> minecraftRequest.getTexture(uniqueId, name, false));
		}, executor).exceptionally(ex -> {
			logger.error("[PlayerProfileHandler] Error get texture for uuid: {}, name: {}", uniqueId, name);
			return null;
		});
	}


	private @NotNull PlayerProfile createPlayerProfile(
		@NotNull final UUID uniqueId,
		@Nullable final String textureURL
	) {
		final var profile = Bukkit.getServer().createProfile(uniqueId);

		if (textureURL != null) {
			final var textures = profile.getTextures();
			try {
				final var url = URI.create(textureURL).toURL();
				textures.setSkin(url);
				profile.setTextures(textures);
			} catch (final MalformedURLException ex) {
				logger.error("[PlayerProfileHandler] Error when setting texture to PlayerProfile.", ex);
				textures.clear();
			}
		}
		profile.update();
		return profile;
	}

}
