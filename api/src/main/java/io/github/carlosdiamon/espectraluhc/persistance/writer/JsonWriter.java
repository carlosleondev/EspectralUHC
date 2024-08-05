package io.github.carlosdiamon.espectraluhc.persistance.writer;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.carlosdiamon.espectraluhc.persistance.ModelCodec;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Function;

public class JsonWriter implements ModelWriter<JsonObject> {

	private final JsonObject jsonObject;

	private JsonWriter(final JsonObject jsonObject) {
		this.jsonObject = jsonObject;
	}

	public static @NotNull JsonWriter create() {
		return new JsonWriter(new JsonObject());
	}

	@Override
	public @NotNull ModelWriter<JsonObject> writeString(
		@NotNull final String key,
		@Nullable final String value
	) {
		jsonObject.addProperty(key, value);
		return this;
	}

	@Override
	public @NotNull ModelWriter<JsonObject> writeUniqueId(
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

	@Override
	public @NotNull ModelWriter<JsonObject> writeNumber(
		final @NotNull String key,
		final @Nullable Number value
	) {
		jsonObject.addProperty(key, value);
		return this;
	}

	@Override
	public @NotNull ModelWriter<JsonObject> writeBoolean(
		final @NotNull String key,
		final boolean value
	) {
		jsonObject.addProperty(key, value);
		return this;
	}

	@Override
	public @NotNull <E> ModelWriter<JsonObject> writeObject(
		@NotNull final String key,
		@Nullable final E value,
		@NotNull final Function<E, JsonObject> serializer
	) {
		jsonObject.add(key, value == null ? JsonNull.INSTANCE : serializer.apply(value));
		return this;
	}

	@Override
	public @NotNull <E> ModelWriter<JsonObject> writeObject(
		final @NotNull String key,
		@Nullable final E value,
		final @NotNull ModelCodec<JsonObject, E> codec
	) {
		return writeObject(key, value, codec::serialize);
	}

	@Override
	public @NotNull <E, C extends Collection<E>> ModelWriter<JsonObject> writeCollection(
		@NotNull final String key,
		@Nullable final C values,
		@NotNull final Function<E, JsonObject> serializer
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

	@Override
	public @NotNull <E, C extends Collection<E>> ModelWriter<JsonObject> writeCollection(
		@NotNull final String key,
		@Nullable final C values,
		@NotNull final ModelCodec<JsonObject, E> codec
	) {
		return writeCollection(key, values, codec::serialize);
	}

	@Override
	public @NotNull <E, C extends Collection<E>> ModelWriter<JsonObject> writeRawCollection(
		@NotNull final String key,
		@Nullable final C values
	) {
		return writeCollection(key, values, value -> new JsonPrimitive(value.toString()).getAsJsonObject());
	}

	@Override
	public @NotNull JsonObject end() {
		return jsonObject;
	}
}
