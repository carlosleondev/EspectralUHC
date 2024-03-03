package io.github.carlosdiamon.espectraluhc.espectraluhc.skin;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class DefaultSkinStorage implements SkinStorage {

	@Override
	public @NotNull PlayerProfile getPlayerProfile(final @NotNull Player player) {
		return player.getPlayerProfile();
	}

}
