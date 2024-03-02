package io.github.carlosdiamon.espectraluhc.skin;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public interface SkinStorage {

	@NotNull PlayerProfile getPlayerProfile(@NotNull final Player player);

}
