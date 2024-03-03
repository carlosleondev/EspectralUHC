package io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.json;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.codec.CodecReader;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class JsonCodecReader
	implements CodecReader {

	private final JsonObject jsonObject;

	private JsonCodecReader(final JsonObject jsonObject) {
		this.jsonObject = jsonObject;
	}

	public static JsonCodecReader create(final JsonObject jsonObject) {
		return new JsonCodecReader(jsonObject);
	}

	@Override
	public String readString(final @NotNull String field) {
		final var json = jsonObject.get(field);
		if (json == null || json.isJsonNull()) {
			return null;
		}

		return json.getAsString();
	}

	@Override
	public Number readNumber(final @NotNull String field) {
		final var json = jsonObject.get(field);
		if (json == null || json.isJsonNull()) {
			return null;
		}

		return json.getAsNumber();
	}

	@Override
	public Boolean readBoolean(final @NotNull String field) {
		final var json = jsonObject.get(field);
		if (json == null || json.isJsonNull()) {
			return null;
		}

		return json.getAsBoolean();
	}

	@Override
	public UUID readUUID(final @NotNull String field) {
		final var str = readString(field);
		return str != null ?
		       UUID.fromString(str) :
		       null;
	}

	@Override
	public <T> T readObject(
		final @NotNull String field,
		final @NotNull Function<JsonElement, T> valueParser
	) {
		final var element = this.jsonObject.get(field);
		if (element == null) {
			return null;
		}
		return valueParser.apply(element);
	}

	@Override
	public <T, C extends Collection<T>> C readCollection(
		final @NotNull String field,
		final @NotNull Function<JsonElement, T> valueParser,
		final @NotNull Function<Integer, C> collectionFactory

	) {
		final var array = this.jsonObject.getAsJsonArray(field);
		if (array == null) {
			return null;
		}
		final var objects = collectionFactory.apply(array.size());
		for (final var element : array) {
			final var object = valueParser.apply(element);
			objects.add(object);
		}
		return objects;
	}

	@Override
	public <T> T[] writeArray(
		final @NotNull String field,
		final @NotNull Class<T> type,
		final @NotNull Function<JsonElement, T> valueParser
	) {
		final var array = this.jsonObject.getAsJsonArray(field);
		if (array == null) {
			return null;
		}
		@SuppressWarnings("unchecked")
		final var objects = (T[]) new Object[array.size()];

		for (int i = 0; i < array.size(); i++) {
			final var element = array.get(i);
			final var object = valueParser.apply(element);
			objects[i] = object;
		}
		return objects;
	}

	@Override
	public <K, V, M extends Map<K, V>> M readMap(
		final @NotNull String field,
		final @NotNull Function<String, K> keyParser,
		final @NotNull Function<JsonElement, V> valueParser,
		final @NotNull Function<Integer, M> mapFactory
	) {
		final var element = this.jsonObject.get(field);
		if (!(element instanceof JsonObject object)) {
			return null;
		}
		final var entrySet = object.entrySet();
		final var map = mapFactory.apply(entrySet.size());
		for (final var entry : entrySet) {
			final var key = keyParser.apply(entry.getKey());
			final var value = valueParser.apply(entry.getValue());
			map.put(key, value);
		}
		return map;
	}
}
