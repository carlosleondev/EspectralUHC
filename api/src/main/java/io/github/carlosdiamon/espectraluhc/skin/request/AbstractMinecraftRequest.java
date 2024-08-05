package io.github.carlosdiamon.espectraluhc.skin.request;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Abstract class for obtaining textures or UUIDs from Minecraft players.
 * This abstract class defines methods for retrieving a player's unique ID and texture.
 * Subclasses should implement the actual logic for these operations.
 *
 * @Author Carlos León
 */
public abstract class AbstractMinecraftRequest {

	/**
	 * Retrieves the unique ID of a premium Minecraft player based on their username.
	 *
	 * @param username the Minecraft player's username, must not be null.
	 * @return the unique ID of the player, or {@code null} if the player does not exist or an error occurs.
	 */
	public abstract @Nullable UUID getUniqueId(@NotNull final String username);

	/**
	 * Retrieves the texture URL of a Minecraft player's skin based on their unique ID.
	 *
	 * @param uniqueId the unique ID of the player, must not be null.
	 * @param username the username player, nullable
	 * @param onlineMode {@code true} if the server is in online mode, {@code false} otherwise.
	 * @return the URL of the player's skin texture, or {@code null} if the texture cannot be retrieved or an error occurs.
	 */
	public abstract @Nullable String getTexture(
		@NotNull final UUID uniqueId,
		@Nullable final String username,
		final boolean onlineMode
	);

}
