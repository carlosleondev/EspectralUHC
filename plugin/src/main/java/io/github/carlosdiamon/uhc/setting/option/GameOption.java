package io.github.carlosdiamon.uhc.setting.option;

import io.github.carlosdiamon.espectraluhc.component.argument.TagMap;
import io.github.carlosdiamon.espectraluhc.component.argument.TagMapImpl;
import io.github.carlosdiamon.espectraluhc.uhc.setting.Setting;
import io.github.carlosdiamon.espectraluhc.util.ChainIterator;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public class GameOption<T>
	implements Setting<T> {

	private final ChainIterator<T> option;
	private T current;

	public GameOption(@NotNull final Collection<T> options) {
		this.option = new ChainIterator<>(options);
		this.current = this.option.current();
	}

	public GameOption(@NotNull final Collection<T> options, @NotNull final T current) {
		this.option = new ChainIterator<>(options);
		this.current = current;
		this.option.setPosition(current);
	}

	public @NotNull ChainIterator<T> option() {
		return this.option;
	}

	@Override
	public void next() {
		this.current = option.next();
	}

	@Override
	public void previous() {
		this.current = option.previous();
	}

	@Override
	public void value(@NotNull final T value) {
		this.current = value;
	}

	@Override
	public T value() {
		return this.current;
	}

	@Override
	public @NotNull Collection<T> values() {
		return this.option.getList();
	}

	@Override
	public @NotNull TagMap holders() {
		final var map = new TagMapImpl("value", 2);
		map.put("current", current);
		map.put("all", values());
		return map;
	}

}
