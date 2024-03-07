package io.github.carlosdiamon.espectraluhc.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerImpl;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.Collection;
import java.util.HashSet;

@Singleton
public class PlayerAdapter implements BackupAdapter<Collection<UhcPlayer>> {
	@Inject private UhcPlayerStorage storage;

	@Override
	public @NotNull JsonElement serialize() {
		final var players = storage.players();
		return JsonCodecWriter.create()
			       .writeCollection("player", players, player ->
				                                           JsonCodecWriter.create()
					                                           .writeUUID("_id", player.uniqueId())
					                                           .writeUUID("teamId", player.teamId())
					                                           .writeString("name", player.username())
					                                           .writeNumber("kills", player.kills())
					                                           .writeBoolean("life", player.isLife())
					                                           .writeBoolean("ride", player.isLife())
					                                           .writeString("channel", player.channel())
					                                           .addJsonElement("sound", serializeSound(player.sound()))
					                                           .write())
			       .write();
	}

	private @Nullable JsonElement serializeSound(@Nullable final Sound sound) {
		if (sound == null) {
			return null;
		}
		return JsonCodecWriter.create()
			       .writeString("name", sound.name().value())
			       .writeNumber("volume", sound.volume())
			       .writeNumber("pitch", sound.pitch())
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
					       jsonPlayerReader.readBoolean("life", true),
					       jsonPlayerReader.readBoolean("ride", true),
					       deserializeSound(jsonPlayerReader.readObject("sound", JsonElement::getAsJsonObject)),
					       jsonPlayerReader.readString("channel", "global")
				       );
							 }, HashSet::new);
	}

	@SuppressWarnings("all") // Suppressing all because Key.key(String)
	private @Nullable Sound deserializeSound(final @Nullable JsonObject jsonObject) {
		if (jsonObject == null) {
			return null;
		}

		try {
			final var key = Key.key(jsonObject.get("name").getAsString());
			return PluginUtil.parseSound(
				key,
				jsonObject.get("volume").getAsFloat(),
				jsonObject.get("pitch").getAsFloat()
			);
		} catch (InvalidKeyException ex) {
			return null;
		}

	}

}
