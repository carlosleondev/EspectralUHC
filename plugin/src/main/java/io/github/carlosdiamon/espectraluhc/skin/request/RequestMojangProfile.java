package io.github.carlosdiamon.espectraluhc.skin.request;

import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.util.URLUtil;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

public class RequestMojangProfile
	implements RequestFun<UUID, String> {

	@Inject private Logger logger;
	private static final String PROFILE_MOJANG = "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false";

	@Override
	public @NotNull Optional<String> request(final @NotNull UUID request) {
		try {
			final var response = URLUtil.getResponse(PROFILE_MOJANG.formatted(request), 5_000);

			if (response.length == 0) {
				return Optional.empty();
			}

			final var jsonObject = JsonParser.parseString(new String(response, StandardCharsets.UTF_8))
				                       .getAsJsonObject();

			if (jsonObject.has("errorMessage")) {
				return Optional.empty();
			}

			final var properties = jsonObject.getAsJsonArray("properties").get(0)
				                       .getAsJsonObject();

			final var texture = properties.get("value").getAsString();
			final var decoded = new String(Base64.getDecoder().decode(texture), StandardCharsets.UTF_8);
			final var decodedJson = JsonParser.parseString(decoded).getAsJsonObject();
			return Optional.of(decodedJson.getAsJsonObject("textures")
				          .getAsJsonObject("SKIN")
				          .get("url")
				          .getAsString());
		} catch (IOException | InterruptedException e) {
			logger.error("Error while Mojang profile request.", e);
		}
		return Optional.empty();
	}
}
