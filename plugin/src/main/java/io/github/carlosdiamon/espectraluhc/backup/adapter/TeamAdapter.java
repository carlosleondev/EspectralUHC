package io.github.carlosdiamon.espectraluhc.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.persistance.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.JsonWriter;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamImpl;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManager;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;

@Singleton
public class TeamAdapter implements BackupAdapter<Collection<UhcTeam>> {

	@Inject private UhcTeamStorage storage;
	@Inject private TeamManager teamManager;

	@Override
	public @NotNull JsonElement serialize() {
		final var teams = storage.teams();
		return JsonWriter.create()
			       .writeCollection("team", teams, team -> {
							 return JsonWriter.create()
								        .writeUniqueId("_id", team.uniqueId())
								        .writeString("name", team.name())
								        .writeObject("color", team.color(), color -> {
									        return JsonWriter.create()
										               .writeString("name", color.name())
										               .writeString("hex", color.hex())
										               .end();
								        })
								        .writeNumber("kills", team.kills())
								        .writeUniqueId("owner", team.owner())
								        .writeRawCollection("members", team.members())
								        .end();
			       })
			       .end();
	}

	@Override
	public @NotNull Collection<UhcTeam> deserialize(final @NotNull JsonObject jsonObject) {
		final var collection = JsonReader.create(jsonObject)
			                       .readCollection("team", HashSet::new, serialized -> {
				                       final var reader = JsonReader.create(serialized);
				                       final var uniqueId = reader.readUniqueId("_id");
				                       var name = reader.readString("name");

															 final var colorReader = JsonReader.create(serialized.getAsJsonObject("color"));

				                       final var color = ColorHex.of(colorReader.readString("name"), colorReader.readString("hex"));
				                       final var icon = reader.readString("icon");
				                       final var life = reader.readBoolean("life");
				                       final var owner = reader.readUniqueId("owner");
															 final var kills = reader.readInt("kills");

															 if (name == null) {
																 name = "???";
															 }

															 final var inventory = teamManager.createInventory(name, color);
															 final var team = new UhcTeamImpl(uniqueId, owner, name, icon, color, inventory, life, kills);

															 final var members = reader.readRawCollection("members", UUID.class, ArrayList::new);

															 if (members != null && !members.isEmpty()) {
																 members.forEach(team::addMember);
															 }

															 return (UhcTeam) team;
			                       });

		return collection == null ? Collections.emptyList() : collection;
	}
}
