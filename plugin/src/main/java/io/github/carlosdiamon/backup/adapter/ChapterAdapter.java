package io.github.carlosdiamon.backup.adapter;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.chapter.Chapters;
import io.github.carlosdiamon.espectraluhc.backup.BackupAdapter;
import io.github.carlosdiamon.espectraluhc.chapter.Chapter;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecReader;
import io.github.carlosdiamon.espectraluhc.persistance.json.JsonCodecWriter;
import io.github.carlosdiamon.espectraluhc.util.InventoryUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@SuppressWarnings("unused")
@Singleton
public class ChapterAdapter implements BackupAdapter<Collection<Chapter>> {

	@Inject private Chapters chapters;
	@Override
	public @NotNull JsonElement serialize() {
		final var chapters = this.chapters.allChapters();
		return JsonCodecWriter.create()
			       .writeCollection("chapter", chapters,
			                        chapter -> JsonCodecWriter.create()
				                                   .writeNumber("_id", chapter.chapterId())
				                                   .writePrimitiveCollection("items", InventoryUtil.itemsToBase64(chapter.items()))
				                                   .addJsonElement("potions", chapterEffects(chapter.effects()))
				                                   .write())
			       .write();
	}

	private @NotNull JsonElement chapterEffects(@NotNull final List<PotionEffect> effects) {
		return JsonCodecWriter.create()
			       .writeCollection("effect", effects,
			                        effect -> JsonCodecWriter.create()
				                                  .writeString("type", effect.getType().getKey().value())
				                                  .writeNumber("duration", effect.getDuration())
				                                  .writeNumber("amplifier", effect.getAmplifier())
				                                  .writeBoolean("ambient",effect.isAmbient())
				                                  .writeBoolean("particles", effect.hasParticles())
				                                  .write())
			       .write();
	}

	@Override
	public @NotNull Collection<Chapter> deserialize(final @NotNull JsonObject jsonObject) {
		return JsonCodecReader.create(jsonObject)
			       .readCollection("chapter", jc -> {
							 final var jo = jc.getAsJsonObject();
							 final var jsonChapterReader = JsonCodecReader.create(jo);
							 return new Chapter(
								 jsonChapterReader.readInt("_id", -1),
								 InventoryUtil.itemsFromBase64(jsonChapterReader.
									                               readCollection("items",
									                                              JsonElement::getAsString,
									                                              ArrayList::new)
								 ),
								 deserializeEffects(jo.get("potions").getAsJsonObject())
							 );
			       }, HashSet::new);
	}

	private Sound sound(@Nullable final String sound) {
		if (sound == null) {
			return null;
		}

		return Sound.valueOf(sound);
	}

	private @NotNull List<PotionEffect> deserializeEffects(@NotNull final JsonObject jsonObject) {
		return JsonCodecReader.create(jsonObject)
			       .readCollection("effect", je -> {
							 final var jsonEffectReader = JsonCodecReader.create(je.getAsJsonObject());
				       final var namespace = NamespacedKey.minecraft(jsonEffectReader.readString("type"));
				       final var type = Registry.POTION_EFFECT_TYPE.get(namespace);

							 if (type == null) {
								 return null;
							 }

							 return new PotionEffect(
								 type,
								 jsonEffectReader.readInt("duration", 0),
								 jsonEffectReader.readInt("amplifier", 0),
								 jsonEffectReader.readBoolean("ambient", false),
								 jsonEffectReader.readBoolean("particles", false)
							 );
			       }, ArrayList::new);
	}

}
