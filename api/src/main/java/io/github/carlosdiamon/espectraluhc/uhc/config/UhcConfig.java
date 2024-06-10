package io.github.carlosdiamon.espectraluhc.uhc.config;

import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Material;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.Set;

@ConfigSerializable
@SuppressWarnings({"FieldMayBeFinal", "FieldCanBeLocal", "unused"})
public class  UhcConfig {

	private int minPlayers = 2;
	private int mindChapterSkip = 4;
	private int borderSize = 1000;
	@Comment("The probability cannot exceed 100%.")
	private DeathBlockSelector deathBlocks = new DeathBlockSelector(Set.of(
		new DeathBlock(Material.DIAMOND_BLOCK, 3),
		new DeathBlock(Material.GOLD_BLOCK, 7),
		new DeathBlock(Material.IRON_BLOCK, 10),
		new DeathBlock(Material.COPPER_BLOCK, 30),
		new DeathBlock(Material.EMERALD_BLOCK, 40)
	));

	@Comment("Gives darkness to all players until the episode begins.")
	private boolean scatterDarkness = true;

	private Sound scatterSound = PluginUtil.parseSound(org.bukkit.Sound.ENTITY_ENDERMAN_TELEPORT.key(), 100f, 0f);

	public Sound scatterSound() {
		return scatterSound;
	}

	public int minPlayers() {
		return minPlayers;
	}

	public DeathBlockSelector deathBlocks() {
		return deathBlocks;
	}

	public boolean scatterDarkness() {
		return scatterDarkness;
	}

	public int mindChapterSkip() {
		return mindChapterSkip;
	}

	public int borderSize() {
		return borderSize;
	}
}
