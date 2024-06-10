package io.github.carlosdiamon.espectraluhc.team.config;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.Arrays;
import java.util.List;

@ConfigSerializable
@SuppressWarnings("FieldMayBeFinal")
public class TeamConfig {

	@Comment("Basic Module")
	private TeamModule module = new TeamModule();
	@Comment("Config Module")
	private TeamSetting setting = new TeamSetting();
	@Comment("Team Creator Module")
	private TeamCreatorModule creator = new TeamCreatorModule();
	@Comment("Inventory Module")
	private TeamInventory inventory = new TeamInventory();

	@ConfigSerializable
	public static class TeamCreatorModule {
		private TeamCustom redTeam = new TeamCustom("[R]", "Red", ColorHex.of("red_team", "#E12112"));
		private TeamCustom blueTeam = new TeamCustom("[B]", "Blue",ColorHex.of("blue_team", "#123BE1"));

		public TeamCustom redTeam() {
			return redTeam;
		}

		public TeamCustom blueTeam() {
			return blueTeam;
		}
	}

	@ConfigSerializable
	public static class TeamModule {

		@Comment("Characters that a device name can accept [https://regexr.com/]")
		private String regex = "^[a-zA-Z0-9_]{3,12}$";
		private String deathIcon = "[Death]";
		private List<String> icons = Arrays.asList(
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

		private List<ColorHex> colors = Arrays.asList(
			ColorHex.of("red", "#E12112"),
			ColorHex.of("orange", "#E18612"),
			ColorHex.of("green", "#47E112"),
			ColorHex.of("cyan", "#12E193"),
			ColorHex.of("blue", "#12D1E1"),
			ColorHex.of("indigo", "#123BE1"),
			ColorHex.of("purple", "#7A12E1"),
			ColorHex.of("violet", "#D112E1"),
			ColorHex.of("pink", "#E112BE"),
			ColorHex.of("candy", "#E11254")
		);

		@Comment("Default team name, do not use \"space\". ({player_name} or {number})")
		private String defaultTeamName = "Team#{number}";

		public String regex() {
			return regex;
		}

		public String deathIcon() {
			return deathIcon;
		}

		public List<String> icons() {
			return icons;
		}

		public List<ColorHex> colors() {
			return colors;
		}

		public String defaultTeamName() {
			return defaultTeamName;
		}
	}

	@ConfigSerializable
	public static class TeamCustom {
		private String icon;
		private String name;
		private ColorHex color;

		public TeamCustom(
			final String icon,
			final String name,
			final ColorHex color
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

		public ColorHex color() {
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
		@Comment("Size of equipment shown in the host menu.")
		private List<Integer> sizes = List.of(1, 2, 3, 4, 5, 10);
		private int defaultTeamSize = 1;
		@Comment("By default players will be able to create their teams, if set to \"false\" " +
		         "these can only be created by hosters and are \"empty\".")
		private boolean defaultCreateTeam = true;
		private boolean defaultTeamInventory = false;
		private boolean defaultFriendlyFire = false;

		public List<Integer> sizes() {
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

	public TeamModule module() {
		return module;
	}
	public TeamSetting setting() {
		return setting;
	}

	public TeamCreatorModule creator() {
		return creator;
	}

	public TeamInventory inventory() {
		return inventory;
	}
}
