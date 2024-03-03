package io.github.carlosdiamon.espectraluhc.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagMap;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagMapImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface UhcTeam extends TagArgument, Serializable {
	@Override
	default @NotNull TagMap holders() {
		final var map = new TagMapImpl("team", 5);
		map.prePut("name", name());
		map.put("icon", icon());
		map.put("captain", captain());
		map.put("members", members());
		map.put("kills", kills());
		map.put("size", members().size());
		return map;
	}
	boolean addPlayer(@NotNull final UhcPlayer player);

	boolean removePlayer(@NotNull final UhcPlayer player);

	boolean removePlayer(@NotNull final UUID uuid);

	@NotNull UUID uniqueId();

	@NotNull String name();
	void name(@NotNull final String name);

	@NotNull TextColor colorKyori();

	@NotNull ColorHex color();

	void color(@NotNull final ColorHex colorHex);

	@NotNull String hexColor();

	@NotNull String icon();

	void icon(@NotNull final String icon);

	UhcPlayer captain();

	void captain(@NotNull final UhcPlayer captain);

	@NotNull Set<UhcPlayer> members();

	void members(@NotNull final Set<UhcPlayer> members);

	boolean isLife();

	void life(final boolean life);

	void incrementKill();

	int kills();

	Inventory inventory();

	void inventory(@NotNull final Inventory inventory);

	boolean contains(@NotNull final UhcPlayer player);

	boolean contains(@Nullable final UUID uuid);

	default List<UhcPlayer> lifePlayers() {
		return members().stream()
			.filter(UhcPlayer::isLife)
			.toList();
	}

}
