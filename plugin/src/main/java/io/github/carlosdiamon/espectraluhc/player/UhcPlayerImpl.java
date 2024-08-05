package io.github.carlosdiamon.espectraluhc.player;

import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

public class UhcPlayerImpl implements UhcPlayer {

	private final UUID uniqueId;
	private final String username;
	private UUID teamId;
	private boolean life;
	private boolean online;
	private int skipChapter;
	private int kills;
	private String channel;
	private Key soundKey;
	private boolean ride;

	public UhcPlayerImpl(
		final UUID uniqueId,
		final UUID teamId,
		final String username,
		final boolean life,
		final int skipChapter,
		final int kills,
		final Key soundKey,
		final boolean ride,
		final String channel
	) {
		this.uniqueId = uniqueId;
		this.teamId = teamId;
		this.username = username;
		this.life = life;
		this.online = false;
		this.skipChapter = skipChapter;
		this.kills = kills;
		this.soundKey = soundKey;
		this.ride = ride;
		this.channel = channel;
	}

	public UhcPlayerImpl(@NotNull final Player player) {
		this.uniqueId = player.getUniqueId();
		this.username = player.getName();
		this.teamId = null;
		this.life = true;
		this.online = true;
		this.skipChapter = 0;
		this.kills = 0;
		this.soundKey = null;
		this.ride = false;
		this.channel = "global";
	}

	@Override
	public @NotNull UUID uniqueId() {
		return uniqueId;
	}

	@Override
	public @Nullable UUID teamId() {
		return teamId;
	}

	@Override
	public @NotNull String username() {
		return username;
	}

	@Override
	public boolean hasTeam() {
		return teamId != null;
	}

	@Override
	public void teamId(final @Nullable UUID teamId) {
		this.teamId = teamId;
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
	public boolean isOnline() {
		return online;
	}

	@Override
	public void online(final boolean online) {
		this.online = online;
	}

	@Override
	public @NotNull String channel() {
		return channel;
	}

	@Override
	public void channel(final @NotNull String channel) {
		this.channel = channel;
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
	public int skipChapter() {
		return skipChapter;
	}

	@Override
	public void skipChapter(final int skipChapter) {
		this.skipChapter = skipChapter;
	}

	@Override
	public void incrementSkipChapter() {
		skipChapter++;
	}

	@Override
	public @Nullable Key soundKey() {
		return soundKey;
	}

	@Override
	public void soundKey(final @Nullable Key soundKey) {
		this.soundKey = soundKey;
	}

	@Override
	public boolean isRide() {
		return ride;
	}

	@Override
	public void ride(final boolean ride) {
		this.ride = ride;
	}

	@Override
	public @Nullable Player player() {
		return Bukkit.getPlayer(uniqueId);
	}

	@Override
	public @NotNull OfflinePlayer offlinePlayer() {
		return Bukkit.getOfflinePlayer(uniqueId);
	}

	@Override
	public String toString() {
		return username;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		final var uhcPlayer = (UhcPlayerImpl) o;
		return uniqueId.equals(uhcPlayer.uniqueId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(uniqueId);
	}
}
