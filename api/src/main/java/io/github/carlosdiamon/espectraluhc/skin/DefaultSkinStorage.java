package io.github.carlosdiamon.espectraluhc.skin;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class DefaultSkinStorage implements SkinStorage {

	@Override
	public @NotNull PlayerProfile getPlayerProfile(final @NotNull Player player) {
		return player.getPlayerProfile();
	}

	@Override
	public void applySkinAndIgnore(
		final @NotNull Player reference,
		final @NotNull Player targetSkin,
		final @NotNull Iterable<Player> playersToIgnore
	) {

	}

	@Override
	public void setSkin(final @NotNull Player reference, final @NotNull Player targetSkin) {
		// TODO ZZZZ
	}

}
