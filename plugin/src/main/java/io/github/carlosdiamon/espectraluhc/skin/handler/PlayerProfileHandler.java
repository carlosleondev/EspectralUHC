package io.github.carlosdiamon.espectraluhc.skin.handler;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.github.carlosdiamon.espectraluhc.skin.MojangSkinApi;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Singleton
public class PlayerProfileHandler {

	@Inject private SkinRestorerHandler restorerHandler;
	@Inject private MojangSkinApi mojangAPI;
	@Inject private Logger logger;
	@Inject private Executor executor;


	public CompletableFuture<PlayerProfile> futurePlayerProfile(
		@NotNull final UUID uniqueId,
		@NotNull final String name
	) {
		return CompletableFuture.supplyAsync(() -> {

			final var textureUrlOptional = restorerHandler.getSkinByStorage(uniqueId);
			final var offlinePlayer = Bukkit.getOfflinePlayer(uniqueId);

			if (textureUrlOptional.isEmpty()) {

				if (offlinePlayer.isOnline()) {
					return offlinePlayer.getPlayerProfile();
				}
				return mojangAPI.getSkinURL(uniqueId, name)
					       .map(textureUrl -> createPlayerProfile(uniqueId, textureUrl))
					       .orElseGet(() -> createPlayerProfile(uniqueId, null));
			}

			return createPlayerProfile(uniqueId, textureUrlOptional.get());
		}, executor);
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
