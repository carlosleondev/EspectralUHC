package io.github.carlosdiamon.espectraluhc.loader;

public interface Loader {

	void load();

	default void unload() {

	}

}
