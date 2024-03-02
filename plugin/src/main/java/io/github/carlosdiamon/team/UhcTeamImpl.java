package io.github.carlosdiamon.team;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class UhcTeamImpl
	implements UhcTeam {

	private final UUID uniqueId;
	private String name;
	private ColorHex colorHex;
	private String icon;
	private UhcPlayer captain;
	private Set<UhcPlayer> members;
	private Inventory inventory;
	private int kills;
	private boolean life;

	public UhcTeamImpl(
		@NotNull final String name,
		@NotNull final ColorHex colorHex,
		@NotNull final String icon,
		@NotNull final UhcPlayer captain
	) {
		this.uniqueId = UUID.randomUUID();
		this.name = name;
		this.colorHex = colorHex;
		this.icon = icon;
		this.captain = captain;
		this.members = new HashSet<>();
		this.kills = 0;
		this.inventory = null;
		this.life = true;
		captain.teamId(this.uniqueId);
		this.members.add(captain);
	}

	public UhcTeamImpl(
		@NotNull final UUID uuid,
		final String name,
		final ColorHex colorHex,
		final String icon,
		final int kills,
		final boolean life
	) {
		this.uniqueId = uuid;
		this.name = name;
		this.captain = null;
		this.members = new HashSet<>();
		this.colorHex = colorHex;
		this.icon = icon;
		this.kills = kills;
		this.inventory = null;
		this.life = life;
	}

	public UhcTeamImpl(
		@NotNull final String name,
		@NotNull final ColorHex colorHex,
		@NotNull final String icon
	) {
		this.uniqueId = UUID.randomUUID();
		this.name = name;
		this.colorHex = colorHex;
		this.icon = icon;
		this.captain = null;
		this.members = new HashSet<>();
		this.kills = 0;
		this.inventory = null;
		this.life = true;
	}

	@Override
	public boolean addPlayer(@NotNull final UhcPlayer player) {
		player.teamId(this.uniqueId);
		return members.add(player);
	}

	@Override
	public boolean removePlayer(@NotNull final UhcPlayer player) {
		if (Objects.equals(captain, player)) {
			captain = null;
		}

		player.teamId(null);
		return members.remove(player);
	}

	@Override
	public boolean removePlayer(final @NotNull UUID uuid) {
		if (Objects.equals(captain.uniqueId(), uuid)) {
			members.remove(captain);
			captain = null;
			return true;
		}

		for (final var member : members) {
			if (member.uniqueId().equals(uuid)) {
				member.teamId(null);
				return members.remove(member);
			}
		}
		return false;
	}

	@Override
	public @NotNull UUID uniqueId() {
		return this.uniqueId;
	}

	@Override
	public @NotNull String name() {
		return this.name;
	}

	@Override
	public void name(final @NotNull String name) {
		this.name = name;
	}

	@Override
	public @NotNull TextColor colorKyori() {
		return colorHex.color();
	}

	@Override
	public @NotNull ColorHex color() {
		return colorHex;
	}

	@Override
	public void color(final @NotNull ColorHex colorHex) {
		this.colorHex = colorHex;
	}

	@Override
	public @NotNull String hexColor() {
		return colorHex.hex();
	}

	@Override
	public @NotNull String icon() {
		return this.icon;
	}

	@Override
	public void icon(final @NotNull String icon) {
		this.icon = icon;
	}

	@Override
	public @Nullable UhcPlayer captain() {
		return this.captain;
	}

	@Override
	public void captain(final @NotNull UhcPlayer captain) {
		this.captain = captain;
	}

	@Override
	public @NotNull Set<UhcPlayer> members() {
		return this.members;
	}

	@Override
	public void members(final @NotNull Set<UhcPlayer> members) {
		this.members = members;
	}

	@Override
	public boolean isLife() {
		return life;
	}

	@Override
	public void life(final boolean life) {
		this.life = life;
	}

	@Override
	public void incrementKill() {
		this.kills++;
	}

	@Override
	public int kills() {
		return kills;
	}

	@Override
	public Inventory inventory() {
		return inventory;
	}

	@Override
	public void inventory(final @NotNull Inventory inventory) {
		this.inventory = inventory;
	}

	@Override
	public boolean contains(final @NotNull UhcPlayer player) {
		for (final var member : members) {
			if (member.uniqueId()
				    .equals(player.uniqueId())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean contains(final @Nullable UUID uuid) {
		if (uuid == null) {
			return false;
		}
		for (final var member : members) {
			if (member.uniqueId()
				    .equals(uuid)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		UhcTeamImpl uhcTeam = (UhcTeamImpl) o;
		return Objects.equals(uniqueId, uhcTeam.uniqueId);
	}

	@Override
	public String toString() {
		return name;
	}

	@Override
	public int hashCode() {
		return Objects.hash(uniqueId);
	}

}
