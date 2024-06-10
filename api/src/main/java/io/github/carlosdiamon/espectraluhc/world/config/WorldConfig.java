package io.github.carlosdiamon.espectraluhc.world.config;

import org.bukkit.Difficulty;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.List;
import java.util.Map;

@ConfigSerializable
public class WorldConfig {

	@Comment("Difficulty of the world when starting the game.")
	private Difficulty difficulty = Difficulty.HARD;

	private boolean ghastDropGold = true;

	@Comment("Border sizes to be displayed in the menu.")
	private List<Integer> borderSizes = List.of(125, 250, 500, 1000, 2000, 3000, 4000, 5000);

	@Comment("World creator module.")
	private WorldCreatorModule worldCreator = new WorldCreatorModule();

	@Comment("Module Lobby.")
	private LobbyModule lobby = new LobbyModule();

	@Comment("Module Loot.")
	private LootModule loot = new LootModule();

	@Comment("Module ChunkyLoader.")
	private ChunkyLoaderModule chunkyLoader = new ChunkyLoaderModule();

	@ConfigSerializable
	public static class WorldCreatorModule {
		private List<String> datapacks = List.of("less_op_villagers213.zip");
		@Comment("This parameter receives a random UUID, to avoid getting an already created world name.")
		private String levelNameFormat = "UHC_%d";

		public List<String> datapacks() {
			return datapacks;
		}

		public String levelNameFormat() {
			return levelNameFormat;
		}
	}
	@ConfigSerializable
	public static class LobbyModule {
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

	@ConfigSerializable
	public static class LootModule {
		@Comment("Indicate structure loot tables modified for the game.")
		private List<String> lootTables = List.of("ancient_city.json");

		public List<String> lootTables() {
			return lootTables;
		}

	}

	@ConfigSerializable
	public static class ChunkyLoaderModule {
		private boolean enabled = true;
		private Map<World.Environment, Integer> load = Map.of(
			World.Environment.NORMAL, 2300,
			World.Environment.CUSTOM, 2300,
			World.Environment.NETHER, 400
		);

		public boolean enabled() {
			return enabled;
		}

		public int validateWorld(@NotNull final World world) {
			return load.getOrDefault(world.getEnvironment(), -1);
		}

	}

	public ChunkyLoaderModule chunkyLoader() {
		return chunkyLoader;
	}

	public LobbyModule lobby() {
		return lobby;
	}

	public LootModule loot() {
		return loot;
	}

	public Difficulty difficulty() {
		return difficulty;
	}

	public List<Integer> borderSizes() {
		return borderSizes;
	}

	public WorldCreatorModule worldCreator() {
		return worldCreator;
	}

	public boolean ghastDropGold() {
		return ghastDropGold;
	}
}
