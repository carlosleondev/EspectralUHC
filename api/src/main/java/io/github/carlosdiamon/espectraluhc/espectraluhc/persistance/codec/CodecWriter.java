package io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.codec;

import com.google.gson.JsonElement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public interface CodecWriter<W> {

	W write();

	CodecWriter<W> addJsonElement(@NotNull final String field, @Nullable final JsonElement value);

	CodecWriter<W> writeString(@NotNull final String field, @Nullable final String value);

	CodecWriter<W> writeNumber(@NotNull final String field, @Nullable final Number value);

	CodecWriter<W> writeBoolean(@NotNull final String field, final boolean value);

	CodecWriter<W> writeUUID(@NotNull final String field, @Nullable final UUID uuid);

	<T> CodecWriter<W> writePrimitiveCollection(
		final @NotNull String field,
		final @NotNull Collection<T> collection
	);

	<T> CodecWriter<W> writeCollection(
		final @NotNull String field,
		final @Nullable Collection<T> collection,
		final @NotNull Function<T, JsonElement> elementWriter
	);

	<T> CodecWriter<W> writeArray(
		final @NotNull String field,
		final @Nullable T[] array,
		final @NotNull Function<T, JsonElement> elementWriter
	);

	<K, V> @NotNull CodecWriter<W> writeMap(
		final @NotNull String field,
		final @Nullable Map<K, V> map,
		final @NotNull Function<K, String> keyWriter,
		final @NotNull Function<V, JsonElement> valueWriter
	);

	default CodecWriter<W> writeEnum(@NotNull final String field, @Nullable final Enum<?> value) {
		return value == null ? this : writeString(field, value.name());
	}

}
