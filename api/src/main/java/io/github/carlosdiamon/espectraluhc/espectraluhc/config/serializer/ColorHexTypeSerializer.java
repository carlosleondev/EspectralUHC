package io.github.carlosdiamon.espectraluhc.espectraluhc.config.serializer;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ColorHex;
import net.kyori.adventure.text.format.TextColor;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.util.Arrays;

public enum ColorHexTypeSerializer implements TypeSerializer<ColorHex> {
	INSTANCE;

	private final String NAME = "name";
	private final String HEX_VALUE = "hex";

	@Override
	public ColorHex deserialize(final Type type, final ConfigurationNode node)
		throws SerializationException {
		final var nameNode = virtualNode(node, NAME);
		final var hexNode = virtualNode(node, HEX_VALUE);

		final var hex = hexNode.getString();

		if (!ColorHex.isValidHex(hex)) {
			throw new SerializationException("Invalid hex value.");
		}

		return new ColorHex(nameNode.getString(), TextColor.fromCSSHexString(hex), hex);
	}

	private ConfigurationNode virtualNode(final ConfigurationNode node, final Object... path)
		throws SerializationException {

		if (!node.hasChild(path)) {
			throw new SerializationException("Missing node at path" + Arrays.toString(path));
		}

		return node.node(path);
	}

	@Override
	public void serialize(final Type type, @Nullable final ColorHex obj, final ConfigurationNode node)
		throws SerializationException {
		if (obj == null) {
			throw new SerializationException("ColorHex cannot be null.");
		}
		node.node(NAME).set(obj.name());
		node.node(HEX_VALUE).set(obj.hex());
	}
}
