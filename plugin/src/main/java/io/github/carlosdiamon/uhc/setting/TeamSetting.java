package io.github.carlosdiamon.uhc.setting;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.uhc.setting.option.BooleanOption;
import io.github.carlosdiamon.uhc.setting.option.GameOption;
import team.unnamed.inject.Inject;

public class TeamSetting {

	private GameOption<Integer> teamSize;
	private BooleanOption createTeam;
	private BooleanOption teamInventory;
	private BooleanOption friendlyFire;

	@Inject
	public TeamSetting(ConfigHandler<TeamConfig> configHandler) {
		final var conf = configHandler.get();

		this.teamSize = new GameOption<>(conf.setting().sizes(), conf.setting().defaultTeamSize());
		this.createTeam = new BooleanOption(conf.setting().defaultCreateTeam());
		this.teamInventory = new BooleanOption(conf.setting().defaultTeamInventory());
		this.friendlyFire = new BooleanOption(conf.setting().defaultFriendlyFire());
	}

	public GameOption<Integer> teamSize() {
		return teamSize;
	}

	public BooleanOption teamInventory() {
		return teamInventory;
	}

	public BooleanOption createTeam() {
		return createTeam;
	}

	public BooleanOption friendlyFire() {
		return friendlyFire;
	}

}
