package io.github.carlosdiamon.espectraluhc.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.persistance.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.JsonWriter;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcImpl;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;
@Singleton
public class GameAdapter implements BackupAdapter<Uhc> {

	@Inject private Uhc uhc;

	@Override
	public @NotNull JsonElement serialize() {
		return JsonWriter.create()
			       .writeUniqueId("_id", uhc.uhcGameId())
			       .writeString("host", uhc.host())
			       .writeNumber("currentChapter", uhc.currentChapter())
			       .writeString("stage", uhc.stage().name())
			       .writeNumber("currentChapterTime", uhc.currentChapterTime())
			       .writeNumber("durationChapter", uhc.durationChapter())
			       .writeNumber("pvpChapter", uhc.pvpChapter())
			       .writeNumber("finalChapter", uhc.finalChapter())
			       .writeNumber("healthChapter", uhc.healthChapter())
			       .writeNumber("aliveTeams", uhc.aliveTeams())
			       .end();
	}

	@Override
	public @NotNull Uhc deserialize(@NotNull final JsonObject jsonObject) {
		final var reader = JsonReader.create(jsonObject);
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
