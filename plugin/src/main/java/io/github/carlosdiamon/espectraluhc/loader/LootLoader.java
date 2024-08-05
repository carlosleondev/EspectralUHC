package io.github.carlosdiamon.espectraluhc.loader;

import com.google.gson.JsonParser;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.loot.LootManager;
import io.github.carlosdiamon.espectraluhc.loot.recipe.LootItem;
import io.github.carlosdiamon.espectraluhc.loot.recipe.LootStructure;
import io.github.carlosdiamon.espectraluhc.loot.recipe.LootStructureImpl;
import io.github.carlosdiamon.espectraluhc.persistance.reader.JsonReader;
import io.github.carlosdiamon.espectraluhc.world.config.WorldConfig;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.intellij.lang.annotations.Subst;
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
	@Inject private ConfigHandler<WorldConfig> configHandler;

	@Override
	public void load() {
		final var paths = configHandler.get().loot().lootTables();

		if (paths.isEmpty()) {
			logger.info("[LootLoader] No loot tables found in the configuration.");
			return;
		}

		try {
			if (!Files.exists(path)) {
				Files.createDirectory(path);
				return;
			}
		} catch (final IOException ex) {
			logger.error("[LootLoader] Error when creating the \"{}\" directory.", path.getFileName(), ex);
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
			}	 catch (final IOException | IllegalArgumentException ex) {
				logger.error("[LootLoader] Error loading loot table {}.", reference, ex);
			}
		});
	}

	private LootStructure loadLootTable(final Path path) throws IOException {
		if (!Files.exists(path)) {
			logger.error("[LootLoader] Loot table {} does not exist.", path.getFileName());
			return null;
		}

		final var json = Files.readString(path, StandardCharsets.UTF_8);
		final var jsonObject = JsonParser.parseString(json).getAsJsonObject();


		final var reader = JsonReader.create(jsonObject);
		@Subst(Key.MINECRAFT_NAMESPACE)
		final var stringKey = reader.readString("loot_type");

		if (stringKey == null) {
			logger.error("[LootLoader] Loot table {} It does not have NamespacedKey, it is empty.", path.getFileName());
			return null;
		}

		final var key = NamespacedKey.fromString(stringKey);

		if (key == null) {
			logger.error("[LootLoader] Loot table {} NamespacedKey provided not valid.", path.getFileName());
			return null;
		}

		final var name = reader.readString("name");
		final var active = reader.readBoolean("active");

		final var structure = new LootStructureImpl(key, name, active);

		final var loots = reader.readCollection("items", ArrayList::new, loot -> {
			final var readerLoot = JsonReader.create(loot);

			@Subst(Key.MINECRAFT_NAMESPACE)
			final var lootStrKey = readerLoot.readString("item");
			final var min = readerLoot.readInt("min");
			final var max = readerLoot.readInt("max");
			final var add = readerLoot.readBoolean("add");

			if (lootStrKey == null) {
				throw new IllegalArgumentException("[LootLoader] The loot table %s, an item does not have a NamespacedKey, it is empty.".formatted(path.getFileName()));
			}

			final var lootKey = NamespacedKey.fromString(lootStrKey);

			if (lootKey == null) {
				throw new IllegalArgumentException("[LootLoader] The loot table %s, an item NamespacedKey provided not valid.".formatted(path.getFileName()));
			}

			return new LootItem(lootKey, min, max, add);
		});

		if (loots == null || loots.isEmpty()) {
			logger.error("[LootLoader] Loot table {} does not have any loot.", path.getFileName());
			return null;
		}

		loots.forEach(structure::addLoot);
		return structure;
	}

}