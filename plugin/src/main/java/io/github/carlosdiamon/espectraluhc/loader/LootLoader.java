package io.github.carlosdiamon.espectraluhc.loader;

import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.LootManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.recipe.LootItem;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.recipe.LootStructure;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loader.Loader;
import io.github.carlosdiamon.espectraluhc.loot.recipe.LootStructureImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import org.bukkit.NamespacedKey;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class LootLoader implements Loader {

	@Inject private LootManager lootManager;
	@Inject @Named("loot-table") private Path path;
	@Inject private Logger logger;
	@Inject private ConfigHandler<UhcConfig> configHandler;

	@Override
	public void load() {
		if (!Files.exists(path)) {
			logger.error("[LootLoader] Loot table directory {} does not exist.", path.getFileName());
			return;
		}

		final var paths = configHandler.get().loot().lootTables();

		if (paths == null || paths.isEmpty()) {
			logger.error("[LootLoader] No loot tables found in the configuration.");
			return;
		}

		paths.forEach(reference -> {
			final var lootPath = path.resolve(reference);
			if (!Files.exists(lootPath)) {
				logger.error("[LootLoader] Loot table {} does not exist.", reference);
				return;
			}
			try {
				final var structure = loadLootTable(lootPath);

				if (structure == null) {
					logger.error("[LootLoader] Loot table {} could not be loaded.", reference);
					return;
				}

				lootManager.addStructure(structure);
			}	 catch (final IOException ex) {
				logger.error("[LootLoader] Error loading loot table {}.", reference, ex);
			}
		});
	}

	// TODO: lazy mode, refactor in future....
	private LootStructure loadLootTable(final Path path) throws IOException {
		if (!Files.exists(path)) {
			logger.error("[LootLoader] Loot table {} does not exist.", path.getFileName());
			return null;
		}

		final var json = Files.readString(path, StandardCharsets.UTF_8);
		final var jsonObject = JsonParser.parseString(json).getAsJsonObject();

		final var reader = JsonCodecReader.create(jsonObject);

		final var structureKey = reader.readObject("loot_type", obj -> NamespacedKey.fromString(obj.getAsString()));

		if (structureKey == null) {
			logger.error("[LootLoader] Loot table {} does not have a loot_type.", path.getFileName());
			return null;
		}

		final var name = reader.readString("name", "unnamed-loot-table");

		final var lootStructure = new LootStructureImpl(structureKey, name);

		ArrayList<LootItem> items = reader.readObject("items", obj -> {
			final var arr = obj.getAsJsonArray();

			if (arr == null || arr.isEmpty()) {
				return new ArrayList<>();
			}
			final var arrList = new ArrayList<LootItem>();

			arr.forEach(item -> {
				final var itemObj = item.getAsJsonObject();
				final var objReader = JsonCodecReader.create(itemObj);
				arrList.add(new LootItem(
					NamespacedKey.fromString(itemObj.get("item").getAsString()),
					objReader.readInt("min", 1),
					objReader.readInt("max", 1),
					objReader.readBoolean("add", true)
				));
			});
			return arrList;
		});

		if (items != null && !items.isEmpty()) {
			items.forEach(lootStructure::addLoot);
		}

		return lootStructure;
	}

}
