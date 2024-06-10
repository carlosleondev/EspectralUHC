package io.github.carlosdiamon.espectraluhc.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import es.revengenetwork.storage.codec.ModelSerializer;
import es.revengenetwork.storage.gson.codec.JsonReader;
import es.revengenetwork.storage.gson.codec.JsonWriter;
import io.github.carlosdiamon.espectraluhc.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.espectraluhc.util.InventoryUtil;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffect;
import org.intellij.lang.annotations.Subst;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

@Singleton
public class ChapterAdapter implements BackupAdapter<Collection<Chapter>> {

	@Inject private ChapterManager chapterManager;
	@Override
	public @NotNull JsonElement serialize() {
		final var chapters = this.chapterManager.allChapters();
		return JsonWriter.create()
			       .writeCollection("chapter", chapters,
			                        chapter -> JsonWriter.create()
				                                   .writeNumber("_id", chapter.chapterId())
				                                   .writeRawCollection("items", InventoryUtil.itemsToBase64(chapter.items()))
				                                   .writeCollection("potions", chapter.effects(), chapterEffects())
				                                   .end())
			       .end();
	}

	private @NotNull ModelSerializer<PotionEffect, JsonObject> chapterEffects() {
		return effect -> JsonWriter.create()
		               .writeString("type", effect.getType().getKey().toString())
		               .writeNumber("duration", effect.getDuration())
		               .writeNumber("amplifier", effect.getAmplifier())
		               .writeBoolean("ambient", effect.isAmbient())
		               .writeBoolean("particles", effect.hasParticles())
		               .end();
	}

	@Override
	public @NotNull Collection<Chapter> deserialize(final @NotNull JsonObject jsonObject) {
		final var collection = JsonReader.create(jsonObject)
			       .readCollection("chapter", HashSet::new, serialized -> {
							 final var reader = JsonReader.create(serialized);
							 final var chapterId = reader.readInt("_id");
				       final var items = InventoryUtil.itemsFromBase64(reader.readRawCollection("items", String.class, ArrayList::new));
				       final var effects = deserializeEffects(jsonObject.getAsJsonObject("potions"));

				       return new Chapter(chapterId, items, effects);
			       });

		if (collection == null) {
			return Collections.emptyList();
		}

		return collection;
	}

	private List<PotionEffect> deserializeEffects(@NotNull final JsonObject jsonObject) {
		final var reader = JsonReader.create(jsonObject);
		return reader.readCollection("potions", ArrayList::new, serialized -> {
			final var readerEffect = JsonReader.create(jsonObject);

			@Subst(Key.MINECRAFT_NAMESPACE)
			final var name = readerEffect.readString("type");

			if (name == null) {
				throw new IllegalArgumentException("Invalid potion effect type.");
			}

			final var namespace = NamespacedKey.minecraft(name);
			final var type = Registry.POTION_EFFECT_TYPE.get(namespace);

			if (type == null) {
				throw new IllegalArgumentException("Invalid potion effect type: " + namespace);
			}

			return new PotionEffect(
				type,
				readerEffect.readInt("duration"),
				readerEffect.readInt("amplifier"),
				readerEffect.readBoolean("ambient"),
				readerEffect.readBoolean("particles")
			);
		});
	}

}
