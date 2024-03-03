package io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.codec.CodecWriter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class JsonCodecWriter implements CodecWriter<JsonObject> {

	private final JsonObject jsonObject;

	private JsonCodecWriter(@NotNull final JsonObject jsonObject) {
		this.jsonObject = jsonObject;
	}

	public static JsonCodecWriter create() {
		return new JsonCodecWriter(new JsonObject());
	}

	@Override
	public JsonObject write() {
		return jsonObject;
	}

	@Override
	public CodecWriter<JsonObject> writeString(
		@NotNull final String field,
		@Nullable final String value
	) {
		if (value != null) {
			jsonObject.addProperty(field, value);
		}
		return this;
	}

	@Override
	public CodecWriter<JsonObject> addJsonElement(
		@NotNull final String field,
		@Nullable final JsonElement value
	) {
		if (value != null) {
			jsonObject.add(field, value);
		}
		return this;
	}

	@Override
	public CodecWriter<JsonObject> writeNumber(
		@NotNull final String field,
		@Nullable final Number value
	) {
		if (value != null) {
			jsonObject.addProperty(field, value);
		}
		return this;
	}

	@Override
	public CodecWriter<JsonObject> writeBoolean(@NotNull final String field, final boolean value) {
		jsonObject.addProperty(field, value);
		return this;
	}

	@Override
	public CodecWriter<JsonObject> writeUUID(
		@NotNull final String field,
		@Nullable final UUID uuid) {
		if (uuid != null) {
			jsonObject.addProperty(field, uuid.toString());
		}
		return this;
	}

	@Override
	public <T> CodecWriter<JsonObject> writePrimitiveCollection(
		final @NotNull String field,
		final @NotNull Collection<T> collection
	) {
		final var array = new JsonArray(collection.size());
		for (final var child : collection) {
			if (child == null) {
				continue;
			}
			array.add(child.toString());
		}
		this.jsonObject.add(field, array);
		return this;
	}

	@Override
	public <T> CodecWriter<JsonObject> writeCollection(
		final @NotNull String field,
		final @Nullable Collection<T> collection,
		final @NotNull Function<T, JsonElement> elementWriter
	) {
		if (collection == null) {
			return this;
		}

		final var array = new JsonArray(collection.size());
		for (final var child : collection) {
			if (child == null) {
				continue;
			}
			final var element = elementWriter.apply(child);
			array.add(element);
		}
		this.jsonObject.add(field, array);
		return this;
	}

	@Override
	public <T> CodecWriter<JsonObject> writeArray(
		final @NotNull String field,
		@Nullable final T[] array,
		final @NotNull Function<T, JsonElement> elementWriter
	) {
		if (array == null) {
			return this;
		}
		final var jsonArray = new JsonArray(array.length);
		for (final var element : array) {
			if (element == null) {
				continue;
			}
			jsonArray.add(elementWriter.apply(element));
		}
		this.jsonObject.add(field, jsonArray);
		return this;
	}

	@Override
	public @NotNull <K, V> CodecWriter<JsonObject> writeMap(
		final @NotNull String field,
		final @Nullable Map<K, V> map,
		final @NotNull Function<K, String> keyWriter,
		final @NotNull Function<V, JsonElement> valueWriter
	) {
		if (map == null) {
			return this;
		}
		final var object = new JsonObject();
		for (final var entry : map.entrySet()) {
			object.add(keyWriter.apply(entry.getKey()), valueWriter.apply(entry.getValue()));
		}
		this.jsonObject.add(field, object);
		return this;
	}

}
