package io.github.carlosdiamon.espectraluhc.skin.request;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public interface RequestFun<R, E> {

	@NotNull Optional<E> request(@NotNull final R request);

}
