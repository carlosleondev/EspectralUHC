package io.github.carlosdiamon.espectraluhc.util;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

public class ChainIterator<T>
	implements Iterator<T> {

	private List<T> list;
	private int index;

	public ChainIterator() {
		this.list = new LinkedList<>();
		this.index = -1;
	}

	public ChainIterator(@NotNull final Collection<T> collection) {
		this.list = new LinkedList<>(collection);
		this.index = 0;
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
		return index > 0;
	}

	@Override
	public T next() {
		if (list.isEmpty()) {
			throw new NoSuchElementException();
		}
		index++;
		if (index >= list.size()) {
			index = 0;
		}
		return list.get(index);
	}

	public T previous() {
		if (list.isEmpty()) {
			throw new NoSuchElementException();
		}
		index--;
		if (index < 0) {
			index = list.size() - 1;
		}

		return list.get(index);
	}

	public void setPosition(T value) {
		final var index = list.indexOf(value);
		this.index = (index != -1) ? index : 0;
	}

	@Override
	public void remove() {
		list.remove(index);
	}

	public void remove(@NotNull T value) {
		list.remove(value);
	}

	public List<T> getList() {
		return list;
	}

	public void setList(final List<T> list) {
		this.list = list;
	}

	public boolean contains(@NotNull final T value) {
		return list.contains(value);
	}

}
