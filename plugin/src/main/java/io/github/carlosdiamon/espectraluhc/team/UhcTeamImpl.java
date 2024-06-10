package io.github.carlosdiamon.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class UhcTeamImpl
	implements UhcTeam {

	private final UUID uniqueId;
	private String name;
	private ColorHex color;
	private String icon;
	private UUID owner;
	private final ArrayList<UUID> members;
	private boolean life;
	private int kills;
	private Inventory inventory;

	public UhcTeamImpl(
		final UUID uniqueId,
		final UUID owner,
		final String name,
		final String icon,
		final ColorHex color,
		final Inventory inventory,
		final boolean life,
		final int kills
	) {
		this.uniqueId = uniqueId;
		this.name = name;
		this.icon = icon;
		this.color = color;
		this.owner = owner;
		this.members = new ArrayList<>();
		this.inventory = inventory;
		this.life = life;
		this.kills = kills;
	}

	public UhcTeamImpl(
		@NotNull final String name,
		@NotNull final String icon,
		@NotNull final ColorHex color,
		@NotNull final Inventory inventory
	) {
		this(UUID.randomUUID(), null, name, icon, color, inventory, true, 0);
	}

	public UhcTeamImpl(
		@NotNull final UhcPlayer owner,
		@NotNull final String name,
		@NotNull final String icon,
		@NotNull final ColorHex color,
		@NotNull final Inventory inventory
	) {
		this(UUID.randomUUID(), owner.uniqueId(), name, icon, color, inventory, true, 0);
		owner.teamId(this.uniqueId);
		this.members.add(owner.uniqueId());
	}

	@Override
	public void addMember(@NotNull final UhcPlayer member) {
		if (contains(member.uniqueId())) {
			return;
		}
		member.teamId(this.uniqueId);
		members.add(member.uniqueId());
	}

	@Override
	public void addMember(final @NotNull UUID memberId) {
		if (contains(memberId)) {
			return;
		}
		members.add(memberId);
	}

	@Override
	public void removeMember(@NotNull final UhcPlayer member) {
		members.remove(member.uniqueId());
		member.teamId(null);
	}

	@Override
	public void removeMember(final @NotNull UUID memberId) {
		members.remove(memberId);
	}

	@Override
	public @NotNull List<UUID> members() {
		return members;
	}

	@Override
	public boolean contains(@NotNull final UUID uniqueId) {
		return members.contains(uniqueId);
	}

	@Override
	public void owner(final @Nullable UUID ownerId) {
		this.owner = ownerId;
	}

	@Override
	public @Nullable UUID owner() {
		return owner;
	}

	@Override
	public @NotNull UUID uniqueId() {
		return uniqueId;
	}

	@Override
	public @NotNull String name() {
		return name;
	}

	@Override
	public void name(final @NotNull String name) {
		this.name = name;
	}

	@Override
	public @NotNull ColorHex color() {
		return color;
	}

	@Override
	public void color(final @NotNull ColorHex color) {
		this.color = color;
	}

	@Override
	public @NotNull String icon() {
		return icon;
	}

	@Override
	public void icon(final @NotNull String icon) {
		this.icon = icon;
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
	public int kills() {
		return kills;
	}

	@Override
	public void incrementKill() {
		kills++;
	}

	@Override
	public void kills(final int kills) {
		this.kills = kills;
	}

	@Override
	public @NotNull Inventory inventory() {
		return inventory;
	}

	@Override
	public void inventory(final @NotNull Inventory inventory) {
		this.inventory = inventory;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		final var team = (UhcTeamImpl) o;
		return uniqueId.equals(team.uniqueId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(uniqueId);
	}

	@Override
	public String toString() {
		return name;
	}
}