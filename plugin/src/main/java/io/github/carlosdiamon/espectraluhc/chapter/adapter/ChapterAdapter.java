package io.github.carlosdiamon.espectraluhc.chapter.adapter;

import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.espectraluhc.persistance.JsonModelCodec;
import io.github.carlosdiamon.espectraluhc.persistance.exception.CodecException;
import io.github.carlosdiamon.espectraluhc.persistance.reader.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.writer.JsonWriter;
import io.github.carlosdiamon.espectraluhc.util.InventoryUtil;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public enum ChapterAdapter
	implements JsonModelCodec<Chapter> {
	INSTANCE;

	@Override
	public @NotNull JsonObject serialize(final @NotNull Chapter entity) {
		return JsonWriter.create()
			       .writeNumber("_id", entity.getId())
			       .writeRawCollection("items", InventoryUtil.itemsToBase64(entity.items()))
			       .writeCollection("effects", entity.effects(), PotionEffectAdapter.INSTANCE)
			       .writeObject("border", entity.border(), obj -> {
							 return JsonWriter.create()
								        .writeNumber("size", obj.size())
								        .writeNumber("seconds", obj.seconds())
								        .end();
			       })
			       .end();
	}

	@Override
	public Chapter deserialize(final @NotNull JsonObject model) throws CodecException {
		final var reader = JsonReader.create(model);

		final var id = reader.readInt("_id");

		if (id < 1) {
			throw new CodecException("The episode identifier (" + id + ") cannot be negative or 0.");
		}

		final var items = reader.readCollection("items",  ArrayList::new, serialized -> {
			return InventoryUtil.itemFromBase64(serialized.getAsString());
		});

		final var effects = reader.readCollection("effects", ArrayList::new, PotionEffectAdapter.INSTANCE);

		final var border = reader.readObject("border", obj -> {
			final var borderReader = JsonReader.create(obj);
			return new Chapter.ChapterBorder(
				borderReader.readInt("size"),
				borderReader.readInt("seconds")
			);
		});

		final var chapter = new Chapter(id);

		if (items != null && !items.isEmpty()) {
			items.forEach(chapter::addItem);
		}

		if (effects != null && !effects.isEmpty()) {
			effects.forEach(chapter::addEffect);
		}

		chapter.border(border);
		return chapter;
	}
}
