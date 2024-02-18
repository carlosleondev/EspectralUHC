package io.github.carlosdiamon.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.uhc.UhcImpl;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;
@SuppressWarnings("unused")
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
			jsonGameReader.readInt("currentChapterTime", 0)
		);
	}
}
