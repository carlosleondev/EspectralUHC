package io.github.carlosdiamon.espectraluhc.persistance.reader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.persistance.ModelCodec;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class JsonReader implements ModelReader<JsonObject> {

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

	@Override
	public @Nullable String readString(@NotNull final String key) {
		final var element = jsonObject.get(key);

		if (element == null) {
			return null;
		}

		return element.getAsString();
	}

	@Override
	public @Nullable UUID readUniqueId(@NotNull final String key) {
		final var element = jsonObject.get(key);

		if (element == null) {
			return null;
		}

		return UUID.fromString(element.getAsString());
	}

	@Override
	public @Nullable Number readNumber(@NotNull final String key) {
		final var element = jsonObject.get(key);

		if (element == null) {
			return null;
		}

		return element.getAsNumber();
	}

	@Override
	public short readShort(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.shortValue();
	}

	@Override
	public int readInt(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.intValue();
	}

	@Override
	public long readLong(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.longValue();
	}

	@Override
	public double readDouble(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.doubleValue();
	}

	@Override
	public float readFloat(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.floatValue();
	}

	@Override
	public byte readByte(@NotNull final String key) {
		final var number = readNumber(key);

		if (number == null) {
			return 0;
		}

		return number.byteValue();
	}

	@Override
	public boolean readBoolean(@NotNull final String key) {
		final var element = jsonObject.get(key);

		if (element == null) {
			return false;
		}

		return element.getAsBoolean();
	}

	@Override
	public <E> @Nullable E readObject(
		@NotNull final String key,
		final @NotNull Function<JsonObject, E> factory
	) {
		final var obj = jsonObject.getAsJsonObject(key);

		if (obj == null) {
			return null;
		}

		return factory.apply(obj);
	}

	@Override
	public <E> @Nullable E readObject(
		final @NotNull String key,
		final @NotNull ModelCodec<JsonObject, E> codec
	) {
		return readObject(key, codec::deserialize);
	}

	@Override
	public <E, C extends Collection<E>> @Nullable C readCollection(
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

	@Override
	public <E, C extends Collection<E>> @Nullable C readCollection(
		@NotNull final String key,
		@NotNull final Function<Integer, C> collectionFactory,
		@NotNull final ModelCodec<JsonObject, E> codec
	) {
		return readCollection(key, collectionFactory, codec::deserialize);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <E, C extends Collection<E>> @Nullable C readRawCollection(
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
