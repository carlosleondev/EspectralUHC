package io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config;

import org.bukkit.Difficulty;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@ConfigSerializable
@SuppressWarnings({"FieldMayBeFinal", "FieldCanBeLocal", "unused"})
public class  UhcConfig {
	@Comment("Module UHC.")
	private UhcModule uhc = new UhcModule();

	@Comment("Module Team.")
	private TeamModule team = new TeamModule();

	@Comment("Module World.")
	private WorldModule world = new WorldModule();

	@Comment("Module Loot.")
	private LootModule loot = new LootModule();

	@ConfigSerializable
	public static class UhcModule {
		@Comment("if it is active, only those who have the permit will be able to.")
		private boolean spectateOnDeath = true;
		private boolean ghastDropGold = true;
		private Sound scatterSound = Sound.ENTITY_ENDERMAN_TELEPORT;
		@Comment("The probability cannot exceed 100%.")
		private DeathBlockSelector deathBlocks = new DeathBlockSelector(Set.of(
			new DeathBlock(Material.DIAMOND_BLOCK, 3),
			new DeathBlock(Material.GOLD_BLOCK, 7),
			new DeathBlock(Material.IRON_BLOCK, 10),
			new DeathBlock(Material.COPPER_BLOCK, 30),
			new DeathBlock(Material.EMERALD_BLOCK, 40)
		));

		public boolean spectateOnDeath() {
			return spectateOnDeath;
		}

		public boolean ghastDropGold() {
			return ghastDropGold;
		}

		public Sound scatterSound() {
			return scatterSound;
		}
		public DeathBlockSelector deathBlocks() {
			return deathBlocks;
		}

	}

	@ConfigSerializable
	public static class LootModule {
		@Comment("Loot tables to be used in the game (path=loot-table).")
		private List<String> lootTables = List.of("ancient_city.json", "pillager_outpost.json");

		public List<String> lootTables() {
			return lootTables;
		}
	}


	@ConfigSerializable
	public static class TeamModule {
		@Comment("ChatFormat - use ComponentResolver by team and player. [<key:value>] and <team_color>, <message>")
		private String format = "<team_color><bold>EQUIPO » <gray><player:username>: <message>";

		@Comment("When joining a team talk via the default team chat")
		private boolean defaultChat = true;

		public String format() {
			return format;
		}

		public boolean defaultChat() {
			return defaultChat;
		}
	}


	@ConfigSerializable
	public static class WorldModule {

		@Comment("this will be replaced by String#Format of java, what it receives is the most significant value of the uuid random.")
		private String levelNameFormat = "UHC_%d";
		private int minPlayers = 2;
		@Comment("Difficulty of the world once the game has started.")
		private Difficulty worldDifficulty = Difficulty.HARD;
		private int defaultBorderSize = 2500;
		private Set<String> blackList = Collections.singleton("lobby");
		private Set<String> datapacks = Collections.singleton("less_op_villagers213.zip");
		private List<Integer> borderSizes = List.of(125, 250, 500, 1000, 2000, 3000, 4000, 5000);

		public int minPlayers() {
			return minPlayers;
		}

		public String levelNameFormat() {
			return levelNameFormat;
		}

		public Difficulty worldDifficulty() {
			return worldDifficulty;
		}

		public int defaultBorderSize() {
			return defaultBorderSize;
		}

		public Set<String> blackList() {
			return blackList;
		}

		public List<Integer> borderSizes() {
			return borderSizes;
		}

		public Set<String> datapacks() {
			return datapacks;
		}
	}

	public UhcModule uhc() {
		return uhc;
	}

	public TeamModule team() {
		return team;
	}

	public WorldModule world() {
		return world;
	}

	public LootModule loot() {
		return loot;
	}
}
