package io.github.carlosdiamon.espectraluhc.uhc.data;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.teleport.LocationService;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.teleport.service.ScatterLocationService;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class GameConfigurationData {

	private int borderSize;
	private LocationService randomLocation;
	private boolean drawChapter;
	private boolean netherEnabled;
	private boolean bedNerfEnabled;
	private boolean nerfStrength;
	private boolean endEnabled;
	private boolean tridentDrop;

	private boolean spectatorEnabled;

	private PotionEffect effect;

	@Inject
	public GameConfigurationData(
		ConfigHandler<UhcConfig> configHandler,
		ScatterLocationService scatterService
	) {
		final var conf = configHandler.get();
		this.drawChapter = conf.uhc().drawChapter();
		this.borderSize = conf.world().defaultBorderSize();
		this.spectatorEnabled = conf.uhc().spectateOnDeath();
		this.randomLocation = scatterService;
		this.bedNerfEnabled = false;
		this.nerfStrength = false;
		this.netherEnabled = true;
		this.endEnabled = true;
		this.tridentDrop = true;
		this.effect = new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, PotionEffect.INFINITE_DURATION, 1);
	}

	public boolean bedNerfEnabled() {
		return bedNerfEnabled;
	}

	public void bedNerfEnabled(final boolean bedNerfEnabled) {
		this.bedNerfEnabled = bedNerfEnabled;
	}

	public boolean nerfStrength() {
		return nerfStrength;
	}

	public void nerfStrength(final boolean nerfStrength) {
		this.nerfStrength = nerfStrength;
	}

	public boolean spectatorEnabled() {
		return spectatorEnabled;
	}

	public void spectatorEnabled(final boolean spectatorEnabled) {
		this.spectatorEnabled = spectatorEnabled;
	}

	public boolean tridentDrop() {
		return tridentDrop;
	}

	public void tridentDrop(final boolean tridentDrop) {
		this.tridentDrop = tridentDrop;
	}

	public int borderSize() {
		return borderSize;
	}

	public void borderSize(final int borderSize) {
		this.borderSize = borderSize;
	}

	public @NotNull LocationService randomLocation() {
		return randomLocation;
	}

	public void randomLocation(@NotNull final LocationService randomLocation) {
		this.randomLocation = randomLocation;
	}

	public boolean drawChapter() {
		return drawChapter;
	}

	public void drawChapter(final boolean drawChapter) {
		this.drawChapter = drawChapter;
	}

	public boolean netherEnabled() {
		return netherEnabled;
	}

	public void netherEnabled(final boolean netherEnabled) {
		this.netherEnabled = netherEnabled;
	}

	public boolean endEnabled() {
		return endEnabled;
	}

	public void endEnabled(final boolean endEnabled) {
		this.endEnabled = endEnabled;
	}

	public void setLevelEffect(final int level) {
		if (level < 0) {
			this.effect = null;
		} else {
			this.effect = new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, PotionEffect.INFINITE_DURATION, level);
		}
	}

	public int levelEffect() {
		return effect.getAmplifier();
	}

	public @Nullable PotionEffect effect() {
		return effect;
	}

}
