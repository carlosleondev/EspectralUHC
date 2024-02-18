package io.github.carlosdiamon.espectraluhc.uhc.setting;

import io.github.carlosdiamon.espectraluhc.component.argument.TagArgument;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface Setting<T> extends TagArgument {
	void next();

	void previous();

	void value(@NotNull final T value);
	T value();

	@NotNull Collection<T> values();


}
