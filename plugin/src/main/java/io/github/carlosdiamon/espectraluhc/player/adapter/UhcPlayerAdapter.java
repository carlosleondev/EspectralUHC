package io.github.carlosdiamon.espectraluhc.player.adapter;

import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.persistance.JsonModelCodec;
import io.github.carlosdiamon.espectraluhc.persistance.exception.CodecException;
import io.github.carlosdiamon.espectraluhc.persistance.reader.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.writer.JsonWriter;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerImpl;
import net.kyori.adventure.key.Key;
import org.intellij.lang.annotations.Subst;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Singleton;

@Singleton
public enum UhcPlayerAdapter
	implements JsonModelCodec<UhcPlayer> {
	INSTANCE;

	@Override
	public @NotNull JsonObject serialize(final @NotNull UhcPlayer entity) {
		final var soundKey = entity.soundKey();

		return JsonWriter.create()
			       .writeUniqueId("_id", entity.uniqueId())
			       .writeUniqueId("teamId", entity.teamId())
			       .writeString("username", entity.username())
			       .writeBoolean("life", entity.isLife())
			       .writeString("soundKey", soundKey == null ? null : soundKey.asString())
			       .writeBoolean("ride", entity.isRide())
			       .writeNumber("kills", entity.kills())
			       .writeString("channel", entity.channel())
			       .end();
	}

	@Override
	public UhcPlayer deserialize(final @NotNull JsonObject model) throws CodecException {
		final var reader = JsonReader.create(model);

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

		return new UhcPlayerImpl(uniqueId, teamId, username, life, 0, kills, soundKey, ride, channel);
	}
}
