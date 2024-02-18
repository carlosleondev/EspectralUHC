package io.github.carlosdiamon.espectraluhc.skin;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface SkinStorage {

	@NotNull PlayerProfile getPlayerProfile(@NotNull final Player player);
	void applySkinAndIgnore(
		@NotNull final Player reference,
		@NotNull final Player targetSkin,
		@NotNull final Iterable<Player> playersToIgnore
	);

	void setSkin(
		@NotNull final Player reference,
		@NotNull final Player targetSkin
	);
}
