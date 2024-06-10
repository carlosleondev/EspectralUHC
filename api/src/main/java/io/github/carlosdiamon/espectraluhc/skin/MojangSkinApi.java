package io.github.carlosdiamon.espectraluhc.skin;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

public interface MojangSkinApi {

	@NotNull Optional<UUID> getUniqueId(@NotNull final String name);

	@NotNull Optional<String> getSkinURL(
		@NotNull UUID uniqueId,
		@NotNull final String name,
		boolean onlineMode
	);

	default @NotNull Optional<String> getSkinURL(
		@NotNull final UUID uniqueId,
		@NotNull final String name
	) {
		return getSkinURL(uniqueId, name, false);
	}

}
