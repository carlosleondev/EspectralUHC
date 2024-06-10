package io.github.carlosdiamon.espectraluhc.skin.handler;

import net.skinsrestorer.api.PropertyUtils;
import net.skinsrestorer.api.SkinsRestorerProvider;
import net.skinsrestorer.api.storage.PlayerStorage;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.Optional;
import java.util.UUID;

@Singleton
public class SkinRestorerHandler {

	private PlayerStorage playerStorage;
	private final Logger logger;

	@Inject
	public SkinRestorerHandler(final Logger logger) {
		this.logger = logger;
		connect();
	}

	public void connect() {
		if (!Bukkit.getServer().getPluginManager().isPluginEnabled("SkinsRestorer")) {
			logger.info("[SkinRestorerHandler] SkinsRestorer plugin not found.");
			return;
		}

		try {
			final var api = SkinsRestorerProvider.get();
			this.playerStorage = api.getPlayerStorage();

			logger.info("[SkinRestorerHandler] SkinRestorer successfully enabled!");
		} catch (final IllegalStateException ex) {
			logger.error("[SkinRestorerHandler] Error while connecting to SkinRestorer API.", ex);
		}
	}

	public @NotNull Optional<String> getSkinByStorage(@NotNull final UUID uniqueId) {
		if (playerStorage == null) {
			return Optional.empty();
		}

		return playerStorage.getSkinOfPlayer(uniqueId).map(PropertyUtils::getSkinTextureUrl);
	}
}
