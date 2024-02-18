package io.github.carlosdiamon.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.util.InventoryUtil;
import io.github.carlosdiamon.team.UhcTeamImpl;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

@SuppressWarnings("unused")
@Singleton
public class TeamAdapter implements BackupAdapter<Collection<UhcTeam>> {

	@Inject private UhcTeamStorage storage;
	@Inject private TeamInventoryHandler inventoryHandler;

	@Override
	public @NotNull JsonElement serialize() {
		final var teams = storage.allTeams();
		return JsonCodecWriter.create()
			       .writeCollection("team", teams, team -> JsonCodecWriter.create()
				                                               .writeUUID("_id", team.uniqueId())
				                                               .writeString("name", team.name())
				                                               .writeString("color", team.hexColor())
				                                               .writeString("icon", team.icon())
				                                               .writeBoolean("life", team.isLife())
				                                               .writeUUID("captain",
					                                               team.captain() != null ?
					                                               team.captain().uniqueId() : null)
				                                               .writePrimitiveCollection("inventory",
				                                                                InventoryUtil.itemsToBase64(team.inventory() != null ? team.inventory().getContents() : null)
				                                               )
				                                               .write())
			       .write();
	}

	@Override
	public @NotNull Collection<UhcTeam> deserialize(final @NotNull JsonObject jsonObject) {
		return JsonCodecReader.create(jsonObject)
			       .readCollection("team", jt -> {
							 final var jsonTeamReader = JsonCodecReader.create(jt.getAsJsonObject());
				       final var team =  new UhcTeamImpl(
					       jsonTeamReader.readUUID("_id"),
					       jsonTeamReader.readString("name"),
					       jsonTeamReader.readString("color"),
					       jsonTeamReader.readString("icon"),
					       jsonTeamReader.readInt("kills", 0),
					       jsonTeamReader.readBoolean("life")
				       );

							 final var inventory = inventoryHandler.createInventory(team);
							 final var items = InventoryUtil.itemsFromBase64(
								 jsonTeamReader.readCollection(
									 "inventory", JsonElement::getAsString, ArrayList::new)
							 );
							 items.forEach(inventory::addItem);
							 team.inventory(inventory);
							 return team;
			       }, HashSet::new);

	}
}
