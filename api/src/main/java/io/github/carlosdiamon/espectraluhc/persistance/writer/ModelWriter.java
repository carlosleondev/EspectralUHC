package io.github.carlosdiamon.espectraluhc.persistance.writer;

import io.github.carlosdiamon.espectraluhc.persistance.ModelCodec;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Function;

public interface ModelWriter<W> {

	@NotNull ModelWriter<W> writeString(
		@NotNull final String key,
		@Nullable final String value
	);

	@NotNull ModelWriter<W> writeUniqueId(
		@NotNull final String key,
		@Nullable final UUID value
	);

	@NotNull ModelWriter<W> writeNumber(
		@NotNull final String key,
		@Nullable final Number value
	);

	@NotNull ModelWriter<W> writeBoolean(
		@NotNull final String key,
		final boolean value
	);

	@NotNull <E> ModelWriter<W> writeObject(
		@NotNull final String key,
		@Nullable final E value,
		@NotNull final Function<E, W> serializer
	);

	@NotNull <E> ModelWriter<W> writeObject(
		@NotNull final String key,
		@Nullable final E value,
		@NotNull final ModelCodec<W, E> codec
	);

	@NotNull <E, C extends Collection<E>> ModelWriter<W> writeCollection(
		@NotNull final String key,
		@Nullable C values,
		@NotNull Function<E, W> serializer
	);

	@NotNull <E, C extends Collection<E>> ModelWriter<W> writeCollection(
		@NotNull final String key,
		@Nullable C values,
		@NotNull ModelCodec<W, E> codec
	);

	@NotNull <E, C extends Collection<E>> ModelWriter<W> writeRawCollection(
		@NotNull final String key,
		@Nullable C values
	);

	@NotNull W end();

}
