package io.github.carlosdiamon.uhc.setting.option;

import io.github.carlosdiamon.espectraluhc.component.argument.TagMap;
import io.github.carlosdiamon.espectraluhc.component.argument.TagMapImpl;
import io.github.carlosdiamon.espectraluhc.uhc.setting.Setting;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;

public class BooleanOption
	implements Setting<Boolean> {

	private boolean value;

	public BooleanOption(final boolean value) {
		this.value = value;
	}

	@Override
	public void next() {
		this.value = !this.value;
	}

	@Override
	public void previous() {
		next();
	}

	@Override
	public void value(final @NotNull Boolean value) {
		this.value = value;
	}

	@Override
	public Boolean value() {
		return value;
	}

	@Override
	public @NotNull Collection<Boolean> values() {
		return Collections.emptyList();
	}

	@Override
	public @NotNull TagMap holders() {
		final var map = new TagMapImpl("value", 2);
		map.put("current", value);
		map.put("all", values());
		return map;
	}
}
