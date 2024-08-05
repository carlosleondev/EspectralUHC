package io.github.carlosdiamon.espectraluhc.team.adapter;

import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.persistance.JsonModelCodec;
import io.github.carlosdiamon.espectraluhc.persistance.exception.CodecException;
import io.github.carlosdiamon.espectraluhc.persistance.reader.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.writer.JsonWriter;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamImpl;
import io.github.carlosdiamon.espectraluhc.util.InventoryUtil;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.UUID;

@Singleton
public enum TeamAdapter implements JsonModelCodec<UhcTeam> {
	INSTANCE;

	@Override
	public @NotNull JsonObject serialize(final @NotNull UhcTeam entity) {
		return JsonWriter.create()
			       .writeUniqueId("_id", entity.uniqueId())
			       .writeString("name", entity.name())
			       .writeObject("color", entity.color(), color -> {
				       return JsonWriter.create()
					              .writeString("name", color.name())
					              .writeString("hex", color.hex())
					              .end();
			       })
			       .writeNumber("kills", entity.kills())
			       .writeUniqueId("owner", entity.owner())
			       .writeRawCollection("members", entity.members())
			       .end();
	}

	@Override
	public UhcTeam deserialize(final @NotNull JsonObject model) throws CodecException {
		final var reader = JsonReader.create(model);

		final var uniqueId = reader.readUniqueId("_id");
		var name = reader.readString("name");

		final var colorReader = JsonReader.create(model.getAsJsonObject("color"));

		final var color = ColorHex.of(colorReader.readString("name"), colorReader.readString("hex"));
		final var icon = reader.readString("icon");
		final var life = reader.readBoolean("life");
		final var owner = reader.readUniqueId("owner");
		final var kills = reader.readInt("kills");

		if (name == null) {
			name = "???";
		}

		final var items = reader.readCollection("inventory", ArrayList::new, json -> {
			final var raw = json.getAsString();
			return InventoryUtil.itemFromBase64(raw);
		});

		final var team = new UhcTeamImpl(uniqueId, owner, name, icon, color, null, life, kills);

		final var members = reader.readRawCollection("members", UUID.class, ArrayList::new);

		if (members != null && !members.isEmpty()) {
			members.forEach(team::addMember);
		}

		return team;
	}
}
