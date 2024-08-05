package io.github.carlosdiamon.espectraluhc.chapter.adapter;

import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.persistance.JsonModelCodec;
import io.github.carlosdiamon.espectraluhc.persistance.exception.CodecException;
import io.github.carlosdiamon.espectraluhc.persistance.reader.JsonReader;
import io.github.carlosdiamon.espectraluhc.persistance.writer.JsonWriter;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

public enum PotionEffectAdapter implements JsonModelCodec<PotionEffect> {
	INSTANCE;

	@Override
	public @NotNull JsonObject serialize(final @NotNull PotionEffect entity) {
		return JsonWriter.create()
			       .writeString("effect", entity.getType().key().asString())
			       .writeNumber("duration", entity.getDuration())
			       .writeNumber("amplifier", entity.getAmplifier())
			       .writeBoolean("ambient", entity.isAmbient())
			       .writeBoolean("particles", entity.hasParticles())
			       .end();
	}

	@Override
	public PotionEffect deserialize(final @NotNull JsonObject model) throws CodecException {
		final var reader = JsonReader.create(model);

		final var effect = reader.readString("effect");

		if (effect == null) {
			throw new CodecException("Effect is null.");
		}

		final var key = NamespacedKey.fromString(effect);

		if (key == null) {
			throw new CodecException("The "+ effect +" effect is not valid.");
		}

		final var type = Registry.POTION_EFFECT_TYPE.get(key);

		if (type == null) {
			throw new CodecException("The namespacedKey used ("+ key +") is not a valid effect type.");
		}

		return new PotionEffect(
			type,
			reader.readInt("duration"),
			reader.readInt("amplifier"),
			reader.readBoolean("ambient"),
			reader.readBoolean("particles")
		);
	}
}
