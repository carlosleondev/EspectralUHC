package io.github.carlosdiamon.espectraluhc.config.serializer;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffect;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.util.Arrays;

public enum PotionEffectSerializer
	implements TypeSerializer<PotionEffect> {
	INSTANCE;
	private final String EFFECT = "effect";
	private final String DURATION = "duration";
	private final String AMPLIFIER = "amplifier";
	private final String PARTICLES = "particles";
	private final String AMBIENT = "ambient";

	@Override
	public PotionEffect deserialize(final Type type, final ConfigurationNode node)
		throws SerializationException {
		final var effectNode = validateNode(node, EFFECT);
		final var durationNode = validateNode(node, DURATION);

		final var key = effectNode.getString();

		final var namespace = (key != null) ? NamespacedKey.fromString(key) : null;

		if (namespace == null) {
			throw new SerializationException("The entered namespace is not valid.");
		}

		final var effectType = Registry.POTION_EFFECT_TYPE.get(namespace);

		if (effectType == null) {
			throw new SerializationException("The effect is invalid.");
		}

		final var duration = durationNode.getInt();

		if (duration < 0) {
			throw new SerializationException("The duration of the effect is not valid (less than -1).");
		}

		final var amplifier = node.node(AMPLIFIER).getInt(0);
		final var particles = node.node(PARTICLES).getBoolean();
		final var ambient = node.node(AMBIENT).getBoolean();


		return new PotionEffect(
			effectType,
			duration,
			amplifier,
			particles,
			ambient
		);
	}

	private ConfigurationNode validateNode(final ConfigurationNode node, final Object... path)
		throws SerializationException {

		if (!node.hasChild(path)) {
			throw new SerializationException("Missing node at path {" + Arrays.toString(path) + "}.");
		}

		return node.node(path);
	}

	@Override
	public void serialize(
		final Type type,
		@Nullable final PotionEffect obj,
		final ConfigurationNode node
	) throws SerializationException {
		if (obj == null) {
			return;
		}

		node.node(EFFECT).set(obj.getType().getKey().asString());
		node.node(DURATION).set(obj.getDuration());
		node.node(AMPLIFIER).set(obj.getAmplifier());
		node.node(PARTICLES).set(obj.hasParticles());
		node.node(AMBIENT).set(obj.isAmbient());
	}
}
