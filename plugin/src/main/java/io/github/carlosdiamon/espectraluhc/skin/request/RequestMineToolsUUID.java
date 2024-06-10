package io.github.carlosdiamon.espectraluhc.skin.request;

import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.util.URLUtil;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

public class RequestMineToolsUUID implements RequestFun<String, UUID> {

	@Inject private Logger logger;
	private static final String UUID_MINETOOLS = "https://api.minetools.eu/uuid/%s";

	@Override
	public @NotNull Optional<UUID> request(final @NotNull String request) {
		try {
			final var response = URLUtil.getResponse(UUID_MINETOOLS.formatted(request), 3_000);
			if (response.length == 0) {
				return Optional.empty();
			}

			final var jsonObject = JsonParser.parseString(new String(response, StandardCharsets.UTF_8))
				                       .getAsJsonObject();

			if (jsonObject.has("status") && "ERR".equals(jsonObject.get("status").getAsString())) {
				return Optional.empty();
			}

			return Optional.of(PluginUtil.dasheUUID(jsonObject.get("id").getAsString()));

		} catch (IOException | InterruptedException e) {
			logger.error("Error while MineTools uuid request.", e);
		}

		return Optional.empty();
	}
}
