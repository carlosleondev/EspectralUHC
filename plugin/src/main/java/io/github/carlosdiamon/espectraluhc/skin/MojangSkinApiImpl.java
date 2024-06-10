package io.github.carlosdiamon.espectraluhc.skin;

import io.github.carlosdiamon.espectraluhc.skin.request.RequestMineToolsProfile;
import io.github.carlosdiamon.espectraluhc.skin.request.RequestMineToolsUUID;
import io.github.carlosdiamon.espectraluhc.skin.request.RequestMojangProfile;
import io.github.carlosdiamon.espectraluhc.skin.request.RequestMojangUUID;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.Optional;
import java.util.UUID;

@Singleton
public class MojangSkinApiImpl implements MojangSkinApi {

	@Inject private RequestMineToolsProfile requestMineToolsProfile;
	@Inject private RequestMineToolsUUID requestMineToolsUUID;
	@Inject private RequestMojangProfile requestMojangProfile;
	@Inject private RequestMojangUUID requestMojangUUID;

	@Override
	public @NotNull Optional<UUID> getUniqueId(final @NotNull String name) {
		final var optional = requestMineToolsUUID.request(name);

		if (optional.isPresent()) {
			return optional;
		}

		return requestMojangUUID.request(name);
	}

	@Override
	public @NotNull Optional<String> getSkinURL(
		@NotNull UUID uniqueId,
		@NotNull final String name,
		final boolean onlineMode
	) {
		if (!onlineMode) {
			uniqueId = getUniqueId(name).orElse(null);
		}

		if (uniqueId == null) {
			return Optional.empty();
		}

		final var optional = requestMineToolsProfile.request(uniqueId);

		if (optional.isPresent()) {
			return optional;
		}

		return requestMojangProfile.request(uniqueId);
	}
}