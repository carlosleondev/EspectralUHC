package io.github.carlosdiamon.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.component.argument.TagArgument;
import io.github.carlosdiamon.espectraluhc.component.argument.TagMap;
import io.github.carlosdiamon.espectraluhc.component.argument.TagMapImpl;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

public interface UhcTeam extends TagArgument, Serializable {
	@Override
	default @NotNull TagMap holders() {
		final var map = new TagMapImpl("team", 8);
		map.prePut("name", name());
		map.put("icon", icon());
		map.put("owner", owner());
		map.put("color", color().hex());
		map.put("members", members());
		map.put("is_life", isLife());
		map.put("size", members().size());
		map.put("kills", kills());
		return map;
	}

	void addMember(@NotNull final UhcPlayer member);

	void addMember(@NotNull final UUID memberId);

	void removeMember(@NotNull final UhcPlayer member);

	void removeMember(@NotNull final UUID memberId);

	@NotNull List<UUID> members();

	boolean contains(@NotNull final UUID uniqueId);

	void owner(@Nullable final UUID ownerId);

	@Nullable UUID owner();

	@NotNull UUID uniqueId();
	
	@NotNull String name();

	void name(@NotNull final String name);

	@NotNull ColorHex color();

	void color(@NotNull final ColorHex color);

	@NotNull String icon();

	void icon(@NotNull final String icon);

	boolean isLife();

	void life(final boolean life);

	int kills();

	void incrementKill();

	void kills(final int kills);

	@NotNull Inventory inventory();

	void inventory(@NotNull final Inventory inventory);

}