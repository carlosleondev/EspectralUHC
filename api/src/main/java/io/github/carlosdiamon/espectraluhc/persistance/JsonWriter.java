package io.github.carlosdiamon.espectraluhc.persistance;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Function;

public class JsonWriter {

	private final JsonObject jsonObject;

	private JsonWriter(final JsonObject jsonObject) {
		this.jsonObject = jsonObject;
	}

	public static @NotNull JsonWriter create() {
		return new JsonWriter(new JsonObject());
	}

	public @NotNull JsonWriter writeUniqueId(
		@NotNull final String key,
		@Nullable final UUID value
	) {
		if (value != null) {
			jsonObject.add(key, new JsonPrimitive(value.toString()));
		} else {
			jsonObject.add(key, JsonNull.INSTANCE);
		}

		return this;
	}

	public @NotNull JsonWriter writeNumber(
		@NotNull final String key,
		@Nullable final Number value
	) {
		jsonObject.addProperty(key, value);
		return this;
	}

	public @NotNull JsonWriter writeBoolean(
		@NotNull final String key,
		final boolean value
	) {
		jsonObject.addProperty(key, value);
		return this;
	}

	public @NotNull <E> JsonWriter writeObject(
		@NotNull final String key,
		@Nullable final E value,
		@NotNull Function<E, JsonObject> serializer
	) {
		jsonObject.add(key,
		               value == null ?
		               JsonNull.INSTANCE :
		               serializer.apply(value));
		return this;
	}

	public @NotNull <E, C extends Collection<E>> JsonWriter writeCollection(
		@NotNull final String key,
		@Nullable C values,
		@NotNull Function<E, JsonElement> serializer
	) {
		if (values == null) {
			jsonObject.add(key, JsonNull.INSTANCE);
		} else {
			final var array = new JsonArray(values.size());

			values.forEach(value -> {
				if (value != null) {
					array.add(serializer.apply(value));
				}
			});
			jsonObject.add(key, array);
		}
		return this;
	}

	public @NotNull <E, C extends Collection<E>> JsonWriter writeRawCollection(
		@NotNull final String key,
		@Nullable C values
	) {
		return writeCollection(key, values, value -> new JsonPrimitive(value.toString()));
	}

	public @NotNull JsonWriter writeString(
		@NotNull final String key,
		@Nullable final String value
	) {
		jsonObject.addProperty(key, value);
		return this;
	}

	public @NotNull JsonObject end() {
		return this.jsonObject;
	}
}
