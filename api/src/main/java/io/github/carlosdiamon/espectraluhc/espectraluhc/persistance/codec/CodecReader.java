package io.github.carlosdiamon.espectraluhc.espectraluhc.persistance.codec;

import com.google.gson.JsonElement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public interface CodecReader {

	String readString(@NotNull final String field);

	Number readNumber(@NotNull final String field);

	Boolean readBoolean(@NotNull final String field);

	UUID readUUID(@NotNull final String field);

	<T> T readObject(
		final @NotNull String field,
		final @NotNull Function<JsonElement, T> valueParser
	);

	<T, C extends Collection<T>> C readCollection(
		final @NotNull String field,
		final @NotNull Function<JsonElement, T> valueParser,
		final @NotNull Function<Integer, C> collectionFactory
	);

	<T> T[] writeArray(
		final @NotNull String field,
		final @NotNull Class<T> type,
		final @NotNull Function<JsonElement, T> valueParser
	);


	<K, V, M extends Map<K, V>> M readMap(
		final @NotNull String field,
		final @NotNull Function<String, K> keyParser,
		final @NotNull Function<JsonElement, V> valueParser,
		final @NotNull Function<Integer, M> mapFactory
	);

	default <E extends Enum<E>> E readEnum(
		@NotNull final String field,
		@NotNull final Class<E> type,
		@Nullable final E def
	) {
		final var value = readString(field);
		return value == null ? def : Enum.valueOf(type, value);
	}

	default <E extends Enum<E>> @Nullable E readEnum(final String field, final Class<E> type) {
		return readEnum(field, type, null);
	}

	default UUID readUUID(
		@NotNull final String field,
		@Nullable final UUID def
	) {
		final var value = this.readString(field);
		return value == null ? def : UUID.fromString(value);
	}

	default boolean readBoolean(
		@NotNull final String field,
		final boolean def
	) {
		final var value = this.readBoolean(field);
		return value == null ? def : value;
	}

	default String readString(
		@NotNull final String field,
		@Nullable final String def
	) {
		final var value = this.readString(field);
		return value == null ? def : value;
	}

	default int readInt(
		@NotNull final String field,
		final int def
	) {
		final var value = this.readNumber(field);
		return value == null ? def : value.intValue();
	}

	default long readLong(
		@NotNull final String field,
		final long def
	) {
		final var value = this.readNumber(field);
		return value == null ? def : value.longValue();
	}

	default double readDouble(
		@NotNull final String field,
		final double def
	) {
		final var value = this.readNumber(field);
		return value == null ? def : value.doubleValue();
	}

	default float readFloat(
		@NotNull final String field,
		final float def
	) {
		final var value = this.readNumber(field);
		return value == null ? def : value.floatValue();
	}

	default byte readByte(
		@NotNull final String field,
		final byte def
	) {
		final var value = this.readNumber(field);
		return value == null ? def : value.byteValue();
	}

	default short readShort(
		@NotNull final String field,
		final short def
	) {
		final var value = this.readNumber(field);
		return value == null ? def : value.shortValue();
	}

}
