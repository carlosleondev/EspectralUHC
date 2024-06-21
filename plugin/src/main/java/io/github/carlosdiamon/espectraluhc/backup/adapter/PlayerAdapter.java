package io.github.carlosdiamon.espectraluhc.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerImpl;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.persistance.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.JsonWriter;
import net.kyori.adventure.key.Key;
import org.intellij.lang.annotations.Subst;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;

@Singleton
public class PlayerAdapter implements BackupAdapter<Collection<UhcPlayer>> {
	@Inject private UhcPlayerStorage storage;

	@Override
	public @NotNull JsonElement serialize() {
		final var players = storage.players();
		return JsonWriter.create()
			       .writeCollection("player", players, player -> {
							 final var soundKey = player.soundKey();
							 return JsonWriter.create()
								        .writeUniqueId("_id", player.uniqueId())
					              .writeUniqueId("teamId", player.teamId())
					              .writeString("username", player.username())
								        .writeBoolean("life", player.isLife())
								        .writeString("soundKey", soundKey == null ? null : soundKey.asString())
								        .writeBoolean("ride", player.isRide())
								        .writeNumber("kills", player.kills())
								        .writeString("channel", player.channel())
								        .end();
			       })
			       .end();
	}

	@Override
	public @NotNull Collection<UhcPlayer> deserialize(final @NotNull JsonObject jsonObject) {
		final var collection = JsonReader.create(jsonObject)
			       .readCollection("player", HashSet::new, serialized -> {
							 final var reader = JsonReader.create(serialized);
				       final var uniqueId = reader.readUniqueId("_id");
				       final var teamId = reader.readUniqueId("teamId");
							 final var username = reader.readString("username");
				       final var life = reader.readBoolean("life");

							 @Subst(Key.MINECRAFT_NAMESPACE)
							 final var soundName = reader.readString("soundKey");
							 final var soundKey = soundName == null ? null : Key.key(soundName);
							 final var ride = reader.readBoolean("ride");
							 final var kills = reader.readInt("kills");
				       final var channel = reader.readString("channel");

							 return (UhcPlayer) new UhcPlayerImpl(uniqueId, teamId, username, life, 0, kills, soundKey, ride, channel);
			       });

		if (collection == null) {
			return Collections.emptyList();
		}
		return collection;
	}
}
