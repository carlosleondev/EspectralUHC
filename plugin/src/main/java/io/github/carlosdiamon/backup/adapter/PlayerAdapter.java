package io.github.carlosdiamon.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.player.UhcPlayerImpl;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.Collection;
import java.util.HashSet;

@SuppressWarnings("unused")
@Singleton
public class PlayerAdapter implements BackupAdapter<Collection<UhcPlayer>> {
	@Inject private UhcPlayerStorage storage;

	@Override
	public @NotNull JsonElement serialize() {
		final var players = storage.allPlayers();
		return JsonCodecWriter.create()
			       .writeCollection("player", players, player ->
				                                           JsonCodecWriter.create()
					                                           .writeUUID("_id", player.uniqueId())
					                                           .writeUUID("teamId", player.teamId())
					                                           .writeString("name", player.username())
					                                           .writeNumber("kills", player.kills())
					                                           .writeBoolean("life", player.isLife())
					                                           .write())
			       .write();
	}

	@Override
	public @NotNull Collection<UhcPlayer> deserialize(final @NotNull JsonObject jsonObject) {
		return JsonCodecReader.create(jsonObject)
			       .readCollection("player", jp -> {
							 final var jsonPlayerReader = JsonCodecReader.create(jp.getAsJsonObject());
				       return new UhcPlayerImpl(
					       jsonPlayerReader.readUUID("_id"),
					       jsonPlayerReader.readUUID("teamId"),
					       jsonPlayerReader.readString("name"),
					       jsonPlayerReader.readInt("kills", 0),
					       jsonPlayerReader.readBoolean("life", true)
				       );
							 }, HashSet::new);
	}
}
