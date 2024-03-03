package io.github.carlosdiamon.espectraluhc.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.InventoryUtil;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

@Singleton
public class TeamAdapter implements BackupAdapter<Collection<UhcTeam>> {

	@Inject private UhcTeamStorage storage;
	@Inject private TeamInventoryHandler inventoryHandler;

	@Override
	public @NotNull JsonElement serialize() {
		final var teams = storage.teams();
		return JsonCodecWriter.create()
			       .writeCollection("team", teams, team -> JsonCodecWriter.create()
				                                               .writeUUID("_id", team.uniqueId())
				                                               .writeString("name", team.name())
				                                               .addJsonElement("color", serializeColor(team.color()))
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

	private @NotNull JsonElement serializeColor(final @NotNull ColorHex color) {
		return JsonCodecWriter.create()
			       .writeString("name", color.name())
			       .writeString("hex", color.hex())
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
					       jsonTeamReader.readObject("color", element -> {
									 final var obj = element.getAsJsonObject();
									 final var name = obj.get("name").getAsString();
									 final var hex = obj.get("hex").getAsString();
									 return ColorHex.of(name, hex);
					       }),
					       jsonTeamReader.readString("icon"),
					       jsonTeamReader.readInt("kills", 0),
					       jsonTeamReader.readBoolean("life")
				       );

							 inventoryHandler.createInventory(team);
							 final var items = InventoryUtil.itemsFromBase64(
								 jsonTeamReader.readCollection(
									 "inventory", JsonElement::getAsString, ArrayList::new)
							 );

							 team.inventory().addItem(items.toArray(ItemStack[]::new));

							 return team;
			       }, HashSet::new);

	}
}
