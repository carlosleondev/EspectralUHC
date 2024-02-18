package io.github.carlosdiamon.espectraluhc.skin;

import com.destroystokyo.paper.profile.PlayerProfile;
import net.skinsrestorer.api.PropertyUtils;
import net.skinsrestorer.api.SkinsRestorerProvider;
import net.skinsrestorer.api.exception.DataRequestException;
import net.skinsrestorer.api.property.SkinApplier;
import net.skinsrestorer.api.storage.PlayerStorage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class SkinRestorerStorage implements SkinStorage {
	private final PlayerStorage playerSkinStorage;
	private final SkinApplier<Player> skinApplier;
	private final Executor executor;
	private final Logger logger;

	public SkinRestorerStorage(
		final @NotNull Executor executor,
		final @NotNull Logger logger
	) {
		final var skinRestorer = SkinsRestorerProvider.get();
		this.playerSkinStorage = skinRestorer.getPlayerStorage();
		this.skinApplier = skinRestorer.getSkinApplier(Player.class);
		this.executor = executor;
		this.logger = logger;

	}

	@Override
	public @NotNull PlayerProfile getPlayerProfile(final @NotNull Player player) {
		final var sk = playerSkinStorage.getSkinOfPlayer(player.getUniqueId());

		if (sk.isEmpty()) {
			return player.getPlayerProfile();
		}

		final URL url;
		try {
			url = new URL(PropertyUtils.getSkinTextureUrl(sk.get()));
		} catch (MalformedURLException e) {
			logger.error("Error while getting skin texture", e);
			return player.getPlayerProfile();
		}

		final var profile = Bukkit.getServer().createProfile(UUID.randomUUID());
		final var textures = profile.getTextures();
		textures.setSkin(url);
		profile.setTextures(textures);
		return profile;
	}

	@Override
	public void applySkinAndIgnore(
		final @NotNull Player reference,
		final @NotNull Player targetSkin,
		final @NotNull Iterable<Player> playersToIgnore
	) {
		// TODO: FUTURE IMPLEMENTATION [NMS :V]
	}

	@Override
	public void setSkin(final @NotNull Player reference, final @NotNull Player targetSkin) {
		CompletableFuture.runAsync(() -> {
			final var sk = playerSkinStorage.getSkinIdOfPlayer(targetSkin.getUniqueId());
			if (sk.isPresent()) {
				final var skinIdentifier = sk.get();
				try {
					playerSkinStorage.setSkinIdOfPlayer(reference.getUniqueId(), skinIdentifier);
					skinApplier.applySkin(reference, skinIdentifier);
				} catch (final DataRequestException ex) {
					logger.error("Error while applying skin", ex);
				}
			} else {
				logger.error("Skin not found");
			}
		}, executor);

	}
}
