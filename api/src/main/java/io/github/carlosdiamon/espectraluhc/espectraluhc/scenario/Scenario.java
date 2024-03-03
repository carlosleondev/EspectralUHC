package io.github.carlosdiamon.espectraluhc.espectraluhc.scenario;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface Scenario extends Listener {

	/**
	 * @return the name of the scenario
	 */
	@NotNull Component name();

	/**
	 * @return the description of the scenario
	 */
	@NotNull List<Component> description();

	/**
	 * @return the material of the scenario
	 */
	@NotNull Material material();

	@NotNull String id();

}
