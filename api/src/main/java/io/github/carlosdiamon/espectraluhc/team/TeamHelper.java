package io.github.carlosdiamon.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface TeamHelper {

	@NotNull String BYPASS_PERMISSION = "host.bypass";

	boolean checkOwner(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final UhcTeam team
	);

	boolean checkOwner(
		@NotNull final UhcPlayer uhcPlayer,
		@NotNull final Player player,
		@NotNull final UhcTeam team
	);

	void notifyTeam(
		@NotNull final String key,
		@NotNull final UhcTeam team,
		@Nullable final TagResolver resolver
	);

	void notifyTeam(
		@NotNull final String key,
		@NotNull final UhcTeam team,
		@Nullable final TagResolver resolver,
		final boolean excludeOwner
	);

}
