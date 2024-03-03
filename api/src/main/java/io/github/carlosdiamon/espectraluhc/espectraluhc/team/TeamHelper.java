package io.github.carlosdiamon.espectraluhc.espectraluhc.team;

import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface TeamHelper {

	String BYPASS_PERMISSION = "espectral.host.bypass";

	boolean checkOwner(
		@NotNull final UhcPlayer player,
		@NotNull final UhcTeam team
	);

	boolean checkMember(
		@NotNull final UhcPlayer player,
		@NotNull final UhcTeam team
	);

	void notifyTeam(
		@NotNull final String key,
		@NotNull final UhcTeam team,
		@Nullable final TagResolver resolver,
		final boolean excludeOwner
	);

}
