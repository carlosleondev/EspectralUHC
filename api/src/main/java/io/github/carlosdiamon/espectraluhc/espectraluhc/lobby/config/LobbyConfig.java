package io.github.carlosdiamon.espectraluhc.espectraluhc.lobby.config;

import org.bukkit.GameMode;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
public class LobbyConfig {

	@Comment("Blocks above the spawn where the lobby will be placed (the spawn is self-assigned at x = 0, z = 0).")
	private int upperBlocks = 90;
	@Comment("The schematic file name in the schematics folder (empty to disable)")
	private String schematic = "lobby.schem";
	@Comment("The game mode players will be set to when they join the lobby.")
	private GameMode lobbyGameMode = GameMode.ADVENTURE;

	public int upperBlocks() {
		return upperBlocks;
	}

	public String schematic() {
		return schematic;
	}

	public GameMode lobbyGameMode() {
		return lobbyGameMode;
	}

}
