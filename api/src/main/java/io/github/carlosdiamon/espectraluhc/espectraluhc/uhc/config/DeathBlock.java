package io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config;

import org.bukkit.Material;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.Objects;

@ConfigSerializable
public class DeathBlock {
	private Material material;
	private int percentage;

	public DeathBlock(final Material material, final int percentage) {
		this.material = material;
		this.percentage = percentage;
	}

	// necesary for configurate
	public DeathBlock() {}

	public Material material() {
		return material;
	}

	public int percentage() {
		return percentage;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		final var that = (DeathBlock) o;
		return material.equals(that.material);
	}

	@Override
	public int hashCode() {
		return Objects.hash(material);
	}
}
