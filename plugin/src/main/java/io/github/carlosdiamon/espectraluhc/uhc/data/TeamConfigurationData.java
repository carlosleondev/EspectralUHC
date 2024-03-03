package io.github.carlosdiamon.espectraluhc.uhc.data;

import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.config.TeamConfig;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class TeamConfigurationData {

	private int teamSize;
	private boolean createTeam;
	private boolean teamInventory;
	private boolean friendlyFire;

	@Inject
	public TeamConfigurationData(ConfigHandler<TeamConfig> configHandler) {
		final var conf = configHandler.get();

		this.teamSize = conf.setting().defaultTeamSize();
		this.createTeam = conf.setting().defaultCreateTeam();
		this.teamInventory = conf.setting().defaultTeamInventory();
		this.friendlyFire = conf.setting().defaultFriendlyFire();
	}

	public int teamSize() {
		return teamSize;
	}

	public void teamSize(final int teamSize) {
		this.teamSize = teamSize;
	}

	public boolean teamInventory() {
		return teamInventory;
	}

	public void teamInventory(final boolean teamInventory) {
		this.teamInventory = teamInventory;
	}

	public boolean createTeam() {
		return createTeam;
	}

	public void createTeam(final boolean createTeam) {
		this.createTeam = createTeam;
	}

	public boolean friendlyFire() {
		return friendlyFire;
	}

	public void friendlyFire(final boolean friendlyFire) {
		this.friendlyFire = friendlyFire;
	}

}
