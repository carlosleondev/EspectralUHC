package io.github.carlosdiamon.player;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

public class UhcPlayerImpl
	implements UhcPlayer {

	private final UUID uniqueId;
	private UUID teamId;
	private String username;
	private int kill;
	private boolean life;

	private boolean teamChat;

	public UhcPlayerImpl(@NotNull final Player player) {
		this.uniqueId = player.getUniqueId();
		this.teamId = null;
		this.username = player.getName();
		this.life = true;
		this.kill = 0;
		this.teamChat = false;
	}

	public UhcPlayerImpl(
		final UUID uniqueId,
		final UUID teamId,
		final String username,
		final int kill,
		final boolean life
	) {
		this.uniqueId = uniqueId;
		this.teamId = teamId;
		this.username = username;
		this.kill = kill;
		this.life = life;
	}

	@Override
	public @NotNull UUID uniqueId() {
		return uniqueId;
	}

	@Override
	public @NotNull String username() {
		return username;
	}

	@Override
	public void username(final @NotNull String username) {
		this.username = username;
	}

	@Override
	public @Nullable UUID teamId() {
		return teamId;
	}

	@Override
	public void teamId(final @Nullable UUID teamId) {
		this.teamId = teamId;
	}

	@Override
	public boolean hasTeam() {
		return teamId != null;
	}

	@Override
	public boolean isLife() {
		return life;
	}

	@Override
	public boolean isTeamChat() {
		return teamChat;
	}

	@Override
	public void teamChat(final boolean teamChat) {
		this.teamChat = teamChat;
	}

	@Override
	public void life(final boolean life) {
		this.life = life;
	}

	@Override
	public int kills() {
		return kill;
	}

	@Override
	public void incrementKill() {
		kill++;
	}

	@Override
	public void kills(final int kills) {
		this.kill = kills;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final var uhcPlayer = (UhcPlayerImpl) o;
		return Objects.equals(uniqueId, uhcPlayer.uniqueId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(uniqueId);
	}
}
