package io.github.carlosdiamon.espectraluhc.loader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.internal.bind.TypeAdapters;
import es.revengenetwork.storage.gson.codec.JsonReader;
import es.revengenetwork.storage.gson.codec.JsonWriter;
import io.github.carlosdiamon.espectraluhc.player.blacklist.BlackListedManager;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.UUID;

public class BlackListedLoader implements Loader {

	// To unify it with lootmanager in the future, for the moment it is a weak implementation.
	private static final String FILE_NAME = "blacklist.json";
	@Inject private BlackListedManager manager;
	@Inject private Path path;
	@Inject private Logger logger;

	@Override
	public void load() {
		final var filePath = path.resolve(FILE_NAME);

		if (Files.notExists(filePath)) {
			logger.info("[BlackListedLoader] Blacklist file not found.");
			return;
		}

		try(final var reader = new com.google.gson.stream.JsonReader(
			Files.newBufferedReader(filePath, StandardCharsets.UTF_8)
		)) {
			final var json = new JsonObject();

			reader.beginObject();
			while(reader.hasNext()) {
				json.add(reader.nextName(), TypeAdapters.JSON_ELEMENT.read(reader));
			}
			reader.endObject();

			final var arr = JsonReader.create(json)
				                .readPrimitiveCollection("blacklist", JsonElement::getAsString, ArrayList::new);

			if (arr == null || arr.isEmpty()) {
				logger.info("[BlackListedLoader] Blacklist file is empty.");
				return;
			}

			arr.forEach(manager::addPlayer);
			logger.info("[BlackListedLoader] Blacklist file loaded.");
		} catch (final IOException ex) {
			logger.error("[BlackListedLoader] Error reading blacklist file.", ex);
		}
	}

	@Override
	public void unload() {
		final var filePath = path.resolve(FILE_NAME);

		final var json = JsonWriter.create()
			                 .writeRawCollection("blacklist", manager.blackListedPlayers())
			                 .end();

		try(final var writer = new com.google.gson.stream.JsonWriter(
			Files.newBufferedWriter(filePath,
			                        StandardCharsets.UTF_8,
			                        StandardOpenOption.CREATE,
			                        StandardOpenOption.WRITE,
			                        StandardOpenOption.TRUNCATE_EXISTING
			))
		) {
			TypeAdapters.JSON_ELEMENT.write(writer, json);
			writer.flush();
			logger.info("[BlackListedLoader] Blacklist file saved.");
		} catch (final IOException ex) {
			logger.error("[BlackListedLoader] Error writing blacklist file.", ex);
		}
	}
}
