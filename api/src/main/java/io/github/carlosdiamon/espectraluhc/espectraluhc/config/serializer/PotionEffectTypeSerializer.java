package io.github.carlosdiamon.espectraluhc.espectraluhc.config.serializer;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffect;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.util.Arrays;

public enum PotionEffectTypeSerializer
	implements TypeSerializer<PotionEffect> {
	INSTANCE;
	private final String EFFECT = "effect";
	private final String DURATION = "duration";
	private final String AMPLIFIER = "amplifier";
	private final String PARTICLES = "particles";

	@Override
	public PotionEffect deserialize(final Type type, final ConfigurationNode node)
		throws SerializationException {
		final var effectNode = virtualNode(node, EFFECT);
		final var durationNode = virtualNode(node, DURATION);
		final var amplifierNode = virtualNode(node, AMPLIFIER);
		final var particlesNode = virtualNode(node, PARTICLES);

		final var strType = effectNode.getString("minecraft:empty");

		final var typeSpaced = NamespacedKey.fromString(strType);

		if (typeSpaced == null) {
			throw new SerializationException("Invalid NameSpacedKey effect type -> " + strType);
		}

		final var potEffect = Registry.POTION_EFFECT_TYPE.get(typeSpaced);

		if (potEffect == null) {
			throw new SerializationException("Potion effect not found -> " + strType);
		}

		return new PotionEffect(
			potEffect,
			durationNode.getInt(PotionEffect.INFINITE_DURATION),
			amplifierNode.getInt(0), particlesNode.getBoolean(true)
		);
	}

	private ConfigurationNode virtualNode(final ConfigurationNode node, final Object... path)
		throws SerializationException {

		if (!node.hasChild(path)) {
			throw new SerializationException("Missing node at path" + Arrays.toString(path));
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

		node.node(EFFECT).set(obj.getType().getKey().toString());
		node.node(DURATION).set(obj.getDuration());
		node.node(AMPLIFIER).set(obj.getAmplifier());
		node.node(PARTICLES).set(obj.hasParticles());
	}
}
