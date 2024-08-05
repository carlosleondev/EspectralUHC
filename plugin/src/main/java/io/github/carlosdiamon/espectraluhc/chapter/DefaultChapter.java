package io.github.carlosdiamon.espectraluhc.chapter;

import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.chapter.adapter.ChapterAdapter;
import io.github.carlosdiamon.espectraluhc.persistance.reader.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.writer.JsonWriter;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

@Singleton
public class DefaultChapter {

	private final String FILE_NAME = "default-chapters.json";

	@Inject private ChapterManager manager;
	@Inject private Logger logger;
	@Inject private Path path;

	public boolean saveChapters() {

		try {
			final var json = JsonWriter.create()
				                 .writeCollection("chapters", manager.allChapters(), ChapterAdapter.INSTANCE)
				                 .end();

			Files.write(path.resolve(FILE_NAME), json.toString().getBytes(), StandardOpenOption.CREATE);
			return true;
		} catch (final IOException ex) {
			logger.error("[DefaultChapters] The chapters could not be saved due to defects.", ex);
		}
		return false;
	}

	public void loadChapters() {
		final var filePath = path.resolve(FILE_NAME);
		try {
			if (!Files.exists(filePath)) {
				Files.createFile(path);
				return;
			}

			final var bytes = Files.readAllBytes(filePath);
			final var json = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8))
				                 .getAsJsonObject();

			final var reader = JsonReader.create(json);
			final var chapters = reader.readCollection("chapters", ArrayList::new, ChapterAdapter.INSTANCE);

			if (chapters != null) {
				chapters.forEach(manager::addChapter);
			}

		} catch (final IOException ex) {
			logger.error("[DefaultChapters] An error occurred when getting the default chapters.", ex);
		}
	}
}
