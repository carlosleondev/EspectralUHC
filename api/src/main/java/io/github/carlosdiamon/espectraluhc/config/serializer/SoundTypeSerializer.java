package io.github.carlosdiamon.espectraluhc.config.serializer;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.intellij.lang.annotations.Subst;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.util.Arrays;

public enum SoundTypeSerializer implements TypeSerializer<Sound> {
	INSTANCE;

	private final String NAME = "name";
	private final String SOURCE = "source";
	private final String VOLUME = "volume";
	private final String PITCH = "pitch";

	@Override
	public Sound deserialize(final Type type, final ConfigurationNode node)
		throws SerializationException {
		final var nameNode = virtualNode(node, NAME);
		final var volumeNode = virtualNode(node, VOLUME);
		final var sourceNode = node.node(SOURCE);
		final var pitchNode = node.node(PITCH);

		@Subst(Key.MINECRAFT_NAMESPACE)
		final var name = nameNode.getString();

		if (name == null) {
			return null;
		}

		final var volume = volumeNode.getFloat(1.0F);
		final var source = Sound.Source.valueOf(sourceNode.getString("master"));
		final var pitch = pitchNode.getFloat(0.0F);

		return Sound.sound(Key.key(name), source, volume, pitch);
	}

	private ConfigurationNode virtualNode(final ConfigurationNode node, final Object... path)
		throws SerializationException {

		if (!node.hasChild(path)) {
			throw new SerializationException("Missing node at path {" + Arrays.toString(path) + "}.");
		}

		return node.node(path);
	}

	@Override
	public void serialize(final Type type, @Nullable final Sound obj, final ConfigurationNode node)
		throws SerializationException {
		if (obj == null) {
			return;
		}

		node.node(NAME).set(obj.name().asString());
		node.node(SOURCE).set(obj.source().name());
		node.node(VOLUME).set(obj.volume());
		node.node(PITCH).set(obj.pitch());
	}
}
