package io.github.carlosdiamon.espectraluhc.persistance;

import io.github.carlosdiamon.espectraluhc.persistance.exception.CodecException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ModelCodec<M, E> {

	@NotNull M serialize(@NotNull final E entity);

	E deserialize(@NotNull final M model) throws CodecException;

}
