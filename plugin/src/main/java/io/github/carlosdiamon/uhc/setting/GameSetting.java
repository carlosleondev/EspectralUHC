package io.github.carlosdiamon.uhc.setting;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.teleport.LocationService;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.teleport.service.EdgesLocationService;
import io.github.carlosdiamon.teleport.service.ScatterLocationService;
import io.github.carlosdiamon.uhc.setting.option.BooleanOption;
import io.github.carlosdiamon.uhc.setting.option.GameOption;
import team.unnamed.inject.Inject;

import java.util.List;

public class GameSetting {

	private GameOption<Integer> borderSize;
	private GameOption<LocationService> randomLocation;
	private BooleanOption netherEnabled;
	private BooleanOption appleRateEnabled;
	private BooleanOption bedNerfEnabled;
	private BooleanOption nerfStrength;
	private BooleanOption endEnabled;
	private BooleanOption tridentDrop;

	private BooleanOption spectatorEnabled;
	private BooleanOption spectatorMember;

	@Inject
	public GameSetting(
		ConfigHandler<UhcConfig> configHandler,
		ScatterLocationService scatterService,
		EdgesLocationService edgesService
	) {
		final var conf = configHandler.get();
		this.borderSize = new GameOption<>(conf.world().borderSizes(), conf.world().defaultBorderSize());
		this.spectatorEnabled = new BooleanOption(conf.uhc().spectateOnDeath());
		this.spectatorMember = new BooleanOption(conf.uhc().spectateMember());
		this.randomLocation = new GameOption<>(List.of(scatterService, edgesService));
		this.appleRateEnabled = new BooleanOption(false);
		this.bedNerfEnabled = new BooleanOption(false);
		this.nerfStrength = new BooleanOption(false);
		this.netherEnabled = new BooleanOption(true);
		this.endEnabled = new BooleanOption(false);
		this.tridentDrop = new BooleanOption(false);
	}

	public BooleanOption appleRateEnabled() {
		return appleRateEnabled;
	}

	public BooleanOption bedNerfEnabled() {
		return bedNerfEnabled;
	}

	public BooleanOption nerfStrength() {
		return nerfStrength;
	}

	public BooleanOption spectatorEnabled() {
		return spectatorEnabled;
	}

	public BooleanOption spectatorMember() {
		return spectatorMember;
	}

	public BooleanOption tridentDrop() {
		return tridentDrop;
	}

	public GameOption<Integer> borderSize() {
		return borderSize;
	}

	public GameOption<LocationService> randomLocation() {
		return randomLocation;
	}

	public BooleanOption netherEnabled() {
		return netherEnabled;
	}

	public BooleanOption endEnabled() {
		return endEnabled;
	}
}
