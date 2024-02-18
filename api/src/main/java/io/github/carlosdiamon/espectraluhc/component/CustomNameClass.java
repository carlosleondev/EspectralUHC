package io.github.carlosdiamon.espectraluhc.component;

import org.jetbrains.annotations.NotNull;

/**
 * Is used for GameOptions that require to display something different
 * from the class name, e.g. (ScatterLocation.java).
 */
public interface CustomNameClass {

	/**
	 * The custom name used in ComponentUtil.java.
	 * @return the custom name.
	 */
	@NotNull String name();

}
