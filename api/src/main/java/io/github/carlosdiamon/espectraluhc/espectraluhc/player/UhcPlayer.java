package io.github.carlosdiamon.espectraluhc.espectraluhc.player;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagMap;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagMapImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.argument.TagArgument;

import net.kyori.adventure.sound.Sound;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.UUID;

public interface UhcPlayer
	extends TagArgument, Serializable {

	@Override
	default @NotNull TagMap holders() {
		final var map = new TagMapImpl("player", 5);
		map.put("uuid", uniqueId());
		map.put("username", username());
		map.put("team_id", teamId());
		map.put("is_life", isLife());
		map.put("kills", kills());
		return map;
	}
	@NotNull UUID uniqueId();

	@NotNull String username();

	void username(@NotNull final String username);

	@Nullable UUID teamId();

	void teamId(@Nullable final UUID teamId);

	boolean hasTeam();

	boolean isLife();

	boolean isTeamChat();

	void teamChat(final boolean teamChat);

	void life(boolean life);

	int kills();

	void incrementKill();

	void kills(int kills);

	boolean isRide();

	void ride(boolean ride);

	void sound(@Nullable final Sound sound);

	@Nullable Sound sound();

	default @Nullable Player player() {
		return Bukkit.getPlayer(uniqueId());
	}

	default boolean isSpectator() {
		final var player = player();
		if (player == null) {
			return false;
		}
		return player.getGameMode() == GameMode.SPECTATOR;
	}

	default boolean isOnline() {
		final var player = player();
		return player != null && player.isOnline();
	}

}
