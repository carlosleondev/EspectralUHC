package io.github.carlosdiamon.espectraluhc.persistance;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class JsonReader {

	private final JsonObject jsonObject;

	private static final Map<Class<?>, Function<JsonElement, Object>> READERS = new HashMap<>();

	static {
		READERS.put(String.class, JsonElement::getAsString);
		READERS.put(Integer.class, JsonElement::getAsInt);
		READERS.put(Long.class, JsonElement::getAsLong);
		READERS.put(Double.class, JsonElement::getAsDouble);
		READERS.put(Float.class, JsonElement::getAsFloat);
		READERS.put(Boolean.class, JsonElement::getAsBoolean);
		READERS.put(Byte.class, JsonElement::getAsByte);
		READERS.put(Short.class, JsonElement::getAsShort);
	}

	private JsonReader(final JsonObject jsonObject) {
		this.jsonObject = jsonObject;
	}

	public static @NotNull JsonReader create(@NotNull final JsonObject jsonObject) {
		return new JsonReader(jsonObject);
	}

	public @Nullable String readString(@NotNull final String key) {
		final var element = jsonObject.get(key);

		if (element == null) {
			return null;
		}

		return element.getAsString();
	}

	public @Nullable UUID readUniqueId(@NotNull final String key) {
		final var element = jsonObject.get(key);

		if (element == null) {
			return null;
		}

		return UUID.fromString(element.getAsString());
	}

	public @Nullable Number readNumber(@NotNull final String key) {
		final var element = jsonObject.get(key);

		if (element == null) {
			return null;
		}

		return element.getAsNumber();
	}

	public short readShort(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.shortValue();
	}

	public int readInt(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.intValue();
	}

	public long readLong(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.longValue();
	}

	public double readDouble(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.doubleValue();
	}

	public float readFloat(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.floatValue();
	}

	public byte readByte(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.byteValue();
	}

	public boolean readBoolean(@NotNull final String key) {
		final var element = jsonObject.getAsJsonObject();

		if (element == null) {
			return false;
		}

		return element.getAsBoolean();
	}

	public @Nullable <E, C extends Collection<E>> C readCollection(
		@NotNull final String key,
		@NotNull final Function<Integer, C> collectionFactory,
		@NotNull final Function<JsonObject, E> deserializer
	) {
		final var array = jsonObject.getAsJsonArray(key);

		if (array == null) {
			return null;
		}

		final var collection = collectionFactory.apply(array.size());
		array.forEach(value -> collection.add(deserializer.apply(value.getAsJsonObject())));
		return collection;
	}

	@SuppressWarnings("unchecked")
	public @Nullable <E, C extends Collection<E>> C readRawCollection(
		@NotNull final String key,
		@NotNull final Class<E> clazz,
		@NotNull final Function<Integer, C> collectionFactory
	) {
		final var array = jsonObject.getAsJsonArray(key);

		if (array == null) {
			return null;
		}

		final var collection = collectionFactory.apply(array.size());

		final var reader = READERS.get(clazz);

		for (final var jsonElement : array) {

			final E element = (E) reader.apply(jsonElement);

			if (element != null) {
				collection.add(element);
			}

		}

		return collection;
	}

}
