package io.github.carlosdiamon.espectraluhc.persistance.reader;

import io.github.carlosdiamon.espectraluhc.persistance.ModelCodec;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Function;

public interface ModelReader<S> {

	@Nullable String readString(@NotNull final String key);

	@Nullable UUID readUniqueId(@NotNull final String key);

	@Nullable Number readNumber(@NotNull final String key);

	short readShort(@NotNull final String key);

	int readInt(@NotNull final String key);

	long readLong(@NotNull final String key);

	double readDouble(@NotNull final String key);

	float readFloat(@NotNull final String key);

	byte readByte(@NotNull final String key);

	boolean readBoolean(@NotNull final String key);

	@Nullable <E> E readObject(
		@NotNull final String key,
		@NotNull final Function<S, E> factory
	);

	@Nullable <E> E readObject(
		@NotNull final String key,
		@NotNull final ModelCodec<S, E> codec
	);

	@Nullable <E, C extends Collection<E>> C readCollection(
		@NotNull final String key,
		@NotNull final Function<Integer, C> collectionFactory,
		@NotNull final Function<S, E> deserializer
	);

	@Nullable <E, C extends Collection<E>> C readCollection(
		@NotNull final String key,
		@NotNull final Function<Integer, C> collectionFactory,
		@NotNull final ModelCodec<S, E> codec
	);

	@Nullable <E, C extends Collection<E>> C readRawCollection(
		@NotNull final String key,
		@NotNull final Class<E> clazz,
		@NotNull final Function<Integer, C> collectionFactory
	);

}
