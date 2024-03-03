package io.github.carlosdiamon.espectraluhc.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.UhcImpl;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;
@Singleton
public class GameAdapter implements BackupAdapter<Uhc> {

	@Inject private Uhc uhc;

	@Override
	public @NotNull JsonElement serialize() {
		return JsonCodecWriter.create()
			       .writeUUID("_id", uhc.uhcGameId())
			       .writeString("host", uhc.host())
			       .writeNumber("currentChapter", uhc.currentChapter())
			       .writeEnum("stage", uhc.stage())
			       .writeNumber("currentChapterTime", uhc.currentChapterTime())
			       .writeNumber("durationChapter", uhc.durationChapter())
			       .writeNumber("pvpChapter", uhc.pvpChapter())
			       .writeNumber("finalChapter", uhc.finalChapter())
			       .writeNumber("healthChapter", uhc.healthChapter())
			       .writeNumber("aliveTeams", uhc.aliveTeams())
			       .write();
	}

	@Override
	public @NotNull Uhc deserialize(@NotNull final JsonObject jsonObject) {
		final var jsonGameReader = JsonCodecReader.create(jsonObject);
		return new UhcImpl(
			jsonGameReader.readUUID("_id"),
			jsonGameReader.readString("host"),
			jsonGameReader.readEnum("stage", Stage.class),
			jsonGameReader.readInt("currentChapter", 0),
			jsonGameReader.readInt("currentChapterTime", 0),
			jsonGameReader.readInt("durationChapter", 0),
			jsonGameReader.readInt("pvpChapter", 0),
			jsonGameReader.readInt("finalChapter", 0),
			jsonGameReader.readInt("healthChapter", 0),
			jsonGameReader.readInt("aliveTeams", 0)
		);
	}
}
