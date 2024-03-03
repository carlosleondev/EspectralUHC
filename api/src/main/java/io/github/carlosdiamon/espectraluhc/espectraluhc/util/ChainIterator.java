package io.github.carlosdiamon.espectraluhc.espectraluhc.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

@ConfigSerializable
public class ChainIterator<T> implements Iterator<T> {
	private List<T> list;
	private transient int index;

	public ChainIterator() {
		this.list = new LinkedList<>();
		this.index = 0;
	}

	public ChainIterator(@NotNull final Collection<T> collection) {
		this.list = new LinkedList<>(collection);
		this.index = 0;
	}

	public ChainIterator(@NotNull final Collection<T> collection, @Nullable final T value) {
		this.list = new LinkedList<>(collection);
		setPosition(value);
	}

	public void add(@NotNull final T value) {
		list.add(value);
	}

	public T getValue(final int index) {
		return list.get(index);
	}

	public T current() {
		return list.get(index);
	}

	@Override
	public boolean hasNext() {
		return index < list.size() - 1;
	}

	public boolean hasPrevious() {
		return index > list.size() + 1;
	}

	@Override
	public T next() {
		if (list.isEmpty()) {
			throw new NoSuchElementException();
		}

		this.index = (index + 1) % list.size();
		return list.get(index);
	}

	public T previous() {
		if (list.isEmpty()) {
			throw new NoSuchElementException();
		}

		if (index <= 0) {
			this.index = list.size() - 1;
			return list.get(index);
		}

		this.index = (index - 1) % list.size();
		return list.get(index);
	}

	public void setPosition(@Nullable final T value) {
		if (value == null) {
			this.index = 0;
			return;
		}
		final var index = list.indexOf(value);
		this.index = (index != -1) ? index : 0;
	}

	@Override
	public void remove() {
		list.remove(index);
	}

	public void remove(@NotNull final T value) {
		list.remove(value);
	}

	public @NotNull List<T> getList() {
		return list;
	}

	public void setList(@NotNull final List<T> list) {
		this.list = list;
	}

	public boolean contains(@NotNull final T value) {
		return list.contains(value);
	}

}
