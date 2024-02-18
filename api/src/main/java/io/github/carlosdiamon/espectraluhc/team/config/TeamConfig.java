package io.github.carlosdiamon.espectraluhc.team.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

@ConfigSerializable
@SuppressWarnings("FieldMayBeFinal")
public class TeamConfig {

	@Comment("Characters that a device name can accept [https://regexr.com/]")
	private String regex = "^[a-zA-Z0-9_]{3,12}$";

	@Comment("Config Module")
	private TeamSetting setting = new TeamSetting();

	@Comment("Inventory Module")
	private TeamInventory inventory = new TeamInventory();

	private String deathIcon = "[Death]";
	private List<String> icons = List.of(
		"[A]",
		"[B]",
		"[C]",
		"[D]",
		"[E]",
		"[F]",
		"[G]",
		"[H]",
		"[I]",
		"[J]"
	);
	private List<String> colors = List.of(
		"#E12112",
		"#E18612",
		"#47E112",
		"#12E193",
		"#12D1E1",
		"#123BE1",
		"#7A12E1",
		"#D112E1",
		"#E112BE",
		"#E11254"
	);

	@Comment("Team name created by the system automatically. (use random team)")
	private String defaultTeamName = "Equipo <player_name>'s";

	private TeamCustom redTeam = new TeamCustom("[R]", "Equipo Rojo", "#E12112");
	private TeamCustom blueTeam = new TeamCustom("[B]", "Equipo Azul","#123BE1");

	@ConfigSerializable
	public static class TeamCustom {
		private String icon;
		private String name;
		private String color;

		public TeamCustom(
			final String icon,
			final String name,
			final String color
		) {
			this.icon = icon;
			this.name = name;
			this.color = color;
		}

		public TeamCustom() {
		}

		public String icon() {
			return icon;
		}

		public String name() {
			return name;
		}

		public String color() {
			return color;
		}
	}

	@ConfigSerializable
	public static class TeamInventory {
		private String title = "<team_color>Inventario de <team:name>";
		@Comment("max 6 rows")
		private int rows = 3;

		public String title() {
			return title;
		}

		public int rows() {
			return rows;
		}
	}

	@ConfigSerializable
	public static class TeamSetting {
		private Set<Integer> sizes = Set.of(1, 2, 3, 4, 5, 10);
		private int defaultTeamSize = 1;
		@Comment("By default players will be able to create their teams, if set to \"false\" " +
		         "these can only be created by hosters and are \"empty\".")
		private boolean defaultCreateTeam = true;
		private boolean defaultTeamInventory = false;
		private boolean defaultFriendlyFire = false;

		public Set<Integer> sizes() {
			return sizes;
		}

		public boolean defaultCreateTeam() {
			return defaultCreateTeam;
		}

		public int defaultTeamSize() {
			return defaultTeamSize;
		}

		public boolean defaultTeamInventory() {
			return defaultTeamInventory;
		}

		public boolean defaultFriendlyFire() {
			return defaultFriendlyFire;
		}
	}

	public String regex() {
		return regex;
	}

	public String deathIcon() {
		return deathIcon;
	}

	public LinkedList<String> shuffleIcons() {
		final var arr = new ArrayList<>(this.icons);
		Collections.shuffle(arr);
		return new LinkedList<>(arr);
	}

	public LinkedList<String> shuffleColors() {
		final var arr = new ArrayList<>(this.colors);
		Collections.shuffle(arr);
		return new LinkedList<>(arr);
	}
	
	public List<String> colors() {
		return colors;
	}

	public TeamSetting setting() {
		return setting;
	}

	public String defaultTeamName() {
		return defaultTeamName;
	}

	public TeamCustom redTeam() {
		return redTeam;
	}

	public TeamInventory inventory() {
		return inventory;
	}

	public TeamCustom blueTeam() {
		return blueTeam;
	}
}
