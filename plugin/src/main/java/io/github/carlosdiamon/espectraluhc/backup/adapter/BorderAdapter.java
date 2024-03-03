package io.github.carlosdiamon.espectraluhc.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.chapter.Chapters;
import io.github.carlosdiamon.espectraluhc.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.chapter.config.ChapterBorder;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecWriter;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.HashMap;
import java.util.Map;

@Singleton
public class BorderAdapter
	implements BackupAdapter<Map<Integer, ChapterBorder>> {

	@Inject private Chapters chapters;

	@Override
	public @NotNull JsonElement serialize() {
		final var borders = chapters.border();
		return JsonCodecWriter.create()
			       .writeMap("borders", borders, Object::toString, key -> {
				       final var chapterBorder = borders.get(key.chapterId());

				       return JsonCodecWriter.create()
					              .writeNumber("chapterId", chapterBorder.chapterId()) // zzz
					              .writeNumber("size", chapterBorder.size())
					              .writeNumber("seconds", chapterBorder.seconds())
					              .write();
			       })
			       .write();
	}

	@Override
	public @NotNull Map<Integer, ChapterBorder> deserialize(final @NotNull JsonObject jsonObject) {
		return JsonCodecReader.create(jsonObject)
			       .readMap("borders", Integer::parseInt, value -> {
				       final var reader = JsonCodecReader.create(value.getAsJsonObject());
				       return new ChapterBorder(
					       reader.readInt("chapterId", -1),
					       reader.readInt("size", -1),
					       reader.readInt("seconds", -1)
				       );
			       }, HashMap::new);
	}
}
