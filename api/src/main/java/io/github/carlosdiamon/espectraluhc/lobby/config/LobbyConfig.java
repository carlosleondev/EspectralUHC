package io.github.carlosdiamon.espectraluhc.lobby.config;

import org.bukkit.GameMode;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
public class LobbyConfig {

	private int upperBlocks = 90;
	@Comment("The schematic file name in the schematics folder (empty to disable)")
	private String schematic = "lobby.schem";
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
