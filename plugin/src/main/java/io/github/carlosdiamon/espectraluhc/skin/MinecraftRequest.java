package io.github.carlosdiamon.espectraluhc.skin;

import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.skin.request.AbstractMinecraftRequest;
import io.github.carlosdiamon.espectraluhc.util.ClientUtil;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

@Singleton
public class MinecraftRequest extends AbstractMinecraftRequest {

	private static final String UUID_MINETOOLS = "https://api.minetools.eu/uuid/%s";
	private static final String UUID_MOJANG = "https://api.mojang.com/users/profiles/minecraft/%s";
	private static final String PROFILE_MINETOOLS = "https://api.minetools.eu/profile/%s";
	private static final String PROFILE_MOJANG = "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false";

	@Inject private Logger logger;

	@Override
	public @Nullable UUID getUniqueId(@NotNull final String username) {
		try {
			var response = ClientUtil.getResponse(UUID_MINETOOLS.formatted(username), 3_000);
			var result = response.getJsonObject();

			if (result.has("status") && !"ERR".equals(result.get("status").getAsString())) {
				return PluginUtil.dasheUUID(result.get("id").getAsString());
			}

			response = ClientUtil.getResponse(UUID_MOJANG.formatted(username), 5_000);

			if (response.statusCode() != 204 && response.statusCode() != 404) {

				result = response.getJsonObject();

				if (!result.has("errorMessage")) {
					return PluginUtil.dasheUUID(result.get("id").getAsString());
				}
			}
		} catch (final IOException | InterruptedException ex) {
			logger.error("[MinecraftRequest] Error obtaining the Unique ID of the player {}.", username, ex);
		}

		return null;
	}

	@Override
	public @Nullable String getTexture(
		@NotNull final UUID uniqueId,
		@Nullable final String username,
		final boolean onlineMode
	) {
		final var referenceId = !onlineMode && username != null ? getUniqueId(username) : uniqueId;

		try {
			var response = ClientUtil.getResponse(PROFILE_MINETOOLS.formatted(referenceId), 3_000);
			var result = response.getJsonObject();

			final var decoded = result.get("decoded");

			if (decoded != null && !decoded.isJsonNull()) {
				return decoded.getAsJsonObject()
					       .getAsJsonObject("textures")
					       .getAsJsonObject("SKIN")
					       .get("url")
					       .getAsString();
			}

			response = ClientUtil.getResponse(PROFILE_MOJANG.formatted(referenceId), 5_000);
			result = response.getJsonObject();

			if (!result.has("errorMessage")) {
				final var properties = result.getAsJsonArray("properties").get(0)
					                       .getAsJsonObject();

				final var texture = properties.get("value").getAsString();
				final var deco = new String(Base64.getDecoder().decode(texture), StandardCharsets.UTF_8);
				final var decodedJson = JsonParser.parseString(deco).getAsJsonObject();
				return decodedJson.getAsJsonObject("textures")
					       .getAsJsonObject("SKIN")
					       .get("url")
					       .getAsString();
			}

		} catch (final IOException | InterruptedException ex) {
			logger.error("[MinecraftRequest] Error obtaining the Profile of the player {}.", uniqueId, ex);
		}
		return null;
	}
}
