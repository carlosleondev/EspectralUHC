package io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config;

import io.github.carlosdiamon.espectraluhc.espectraluhc.util.RandomUtil;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import java.util.HashSet;
import java.util.Set;

@ConfigSerializable
public class DeathBlockSelector {

	private final Set<DeathBlock> deathBlocks;

	public DeathBlockSelector(final Set<DeathBlock> deathBlocks) {
		this.deathBlocks = deathBlocks;
	}

	public DeathBlockSelector() {
		this.deathBlocks = new HashSet<>();
	}

	public DeathBlock getDeathBlock() {
		final var totalPercentage = deathBlocks.stream()
				.mapToInt(DeathBlock::percentage)
				.sum();
		final var rd = RandomUtil.randomInt(totalPercentage);

		var cumulativePercentage = 0;

		for (DeathBlock block : deathBlocks) {
			cumulativePercentage += block.percentage();
			if (rd < cumulativePercentage) {
				return block;
			}
		}

		throw new IllegalStateException("No death block selected, exceed the percentage 100%");
	}

	public Set<DeathBlock> deathBlocks() {
		return deathBlocks;
	}

}
