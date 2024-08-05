package io.github.carlosdiamon.espectraluhc.uhc.adapter;

import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.persistance.JsonModelCodec;
import io.github.carlosdiamon.espectraluhc.persistance.exception.CodecException;
import io.github.carlosdiamon.espectraluhc.persistance.reader.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.writer.JsonWriter;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcImpl;
import org.jetbrains.annotations.NotNull;

public enum GameAdapter implements JsonModelCodec<Uhc> {
	INSTANCE;

	@Override
	public @NotNull JsonObject serialize(final @NotNull Uhc entity) {
		return JsonWriter.create()
			       .writeUniqueId("_id", entity.uhcGameId())
			       .writeString("host", entity.host())
			       .writeNumber("currentChapter", entity.currentChapter())
			       .writeString("stage", entity.stage().name())
			       .writeNumber("currentChapterTime", entity.currentChapterTime())
			       .writeNumber("durationChapter", entity.durationChapter())
			       .writeNumber("pvpChapter", entity.pvpChapter())
			       .writeNumber("finalChapter", entity.finalChapter())
			       .writeNumber("healthChapter", entity.healthChapter())
			       .writeNumber("aliveTeams", entity.aliveTeams())
			       .end();
	}

	@Override
	public Uhc deserialize(final @NotNull JsonObject model) throws CodecException {
		final var reader = JsonReader.create(model);
		return new UhcImpl(
			reader.readUniqueId("_id"),
			reader.readString("host"),
			Stage.valueOf(reader.readString("stage")),
			reader.readInt("currentChapter"),
			reader.readInt("currentChapterTime"),
			reader.readInt("durationChapter"),
			reader.readInt("pvpChapter"),
			reader.readInt("finalChapter"),
			reader.readInt("healthChapter"),
			reader.readInt("aliveTeams")
		);
	}
}
