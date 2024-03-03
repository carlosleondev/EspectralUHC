package io.github.carlosdiamon.espectraluhc.espectraluhc.skin;

import com.destroystokyo.paper.profile.PlayerProfile;
import net.skinsrestorer.api.PropertyUtils;
import net.skinsrestorer.api.SkinsRestorerProvider;
import net.skinsrestorer.api.storage.PlayerStorage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import javax.inject.Inject;
import java.net.MalformedURLException;
import java.net.URL;

public class SkinRestorerStorage implements SkinStorage {
	private final PlayerStorage playerSkinStorage;
	@Inject private Logger logger;

	public SkinRestorerStorage(
		final @NotNull Logger logger
	) {
		final var skinRestorer = SkinsRestorerProvider.get();
		this.playerSkinStorage = skinRestorer.getPlayerStorage();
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
			logger.error("[SkinRestorerStorage] Error while getting skin texture", e);
			return player.getPlayerProfile();
		}

		final var profile = Bukkit.getServer().createProfile(player.getUniqueId());
		final var textures = profile.getTextures();

		textures.setSkin(url);
		profile.setTextures(textures);
		return profile;
	}


}
