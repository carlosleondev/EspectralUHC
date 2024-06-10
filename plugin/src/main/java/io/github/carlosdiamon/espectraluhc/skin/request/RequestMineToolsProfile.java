package io.github.carlosdiamon.espectraluhc.skin.request;

import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.util.URLUtil;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

public class RequestMineToolsProfile implements RequestFun<UUID, String> {

	@Inject private Logger logger;
	private static final String SKIN_MINETOOLS = "https://api.minetools.eu/profile/%s";

	@Override
	public @NotNull Optional<String> request(final @NotNull UUID request) {
		try {
			final var response = URLUtil.getResponse(SKIN_MINETOOLS.formatted(request), 3_000);
			if (response.length == 0) {
				return Optional.empty();
			}

			final var jsonObject = JsonParser.parseString(new String(response, StandardCharsets.UTF_8))
				                       .getAsJsonObject();

			final var decoded = jsonObject.get("decoded");

			if (decoded == null || decoded.isJsonNull()) {
				return Optional.empty();
			}

			final var result = decoded.getAsJsonObject()
				                   .getAsJsonObject("textures")
				                   .getAsJsonObject("SKIN")
				                   .get("url")
				                   .getAsString();
			return Optional.of(result);

		} catch (IOException | InterruptedException e) {
			logger.error("Error while MineTools uuid request.", e);
		}
		return Optional.empty();
	}
}
