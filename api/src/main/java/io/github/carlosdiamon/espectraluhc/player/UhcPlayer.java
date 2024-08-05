package io.github.carlosdiamon.espectraluhc.player;

import io.github.carlosdiamon.espectraluhc.component.argument.TagMap;
import io.github.carlosdiamon.espectraluhc.component.argument.TagMapImpl;
import io.github.carlosdiamon.espectraluhc.component.argument.TagArgument;

import net.kyori.adventure.key.Key;
import org.bukkit.OfflinePlayer;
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
		map.put("team_id", teamId());
		map.put("is_life", isLife());
		map.put("channel", channel());
		map.put("skip_chapter", skipChapter());
		return map;
	}

	@NotNull UUID uniqueId();

	@Nullable UUID teamId();

	@NotNull String username();

	boolean hasTeam();

	void teamId(@Nullable final UUID teamId);

	boolean isLife();

	void life(final boolean life);

	boolean isOnline();

	void online(final boolean online);

	@NotNull String channel();

	void channel(@NotNull final String channel);

	int kills();

	void incrementKill();

	int skipChapter();

	void skipChapter(final int skipChapter);

	void incrementSkipChapter();

	// TODO: in other versions move

	@Nullable Key soundKey();

	void soundKey(@Nullable final Key soundKey);

	boolean isRide();

	void ride(final boolean ride);

	@Nullable Player player();

	@NotNull OfflinePlayer offlinePlayer();

}
