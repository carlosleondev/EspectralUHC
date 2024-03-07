package io.github.carlosdiamon.espectraluhc.channel.instance;

import io.github.carlosdiamon.espectraluhc.channel.AbstractChannel;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.TeamHelper;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

public class TeamChannel extends AbstractChannel {

	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private TeamHelper teamHelper;

	@Override
	public void send(
		final @NotNull Player player,
		final @NotNull Component message
	) {
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcPlayer == null) {
			return;
		}

		final var team = teamStorage.getTeam(uhcPlayer.teamId());

		if (team == null) {
			messageHandler.send(player, "team.error.no-team", DecorationType.ERROR);
			return;
		}

		final var viewers = viewers();
		final var basicResolver = resolver(player, message);
		final var teamResolver = TagResolver.resolver(
			Placeholder.parsed("team_name", team.name()),
			Placeholder.styling("team_color", team.colorKyori())
		);

		final var msg = messageHandler.replacing(player, "channel.team", basicResolver, teamResolver);


		for (final var viewer : viewers) {
			final var uhcViewer = playerStorage.getPlayer(viewer.getUniqueId());

			if (uhcViewer == null || !uhcViewer.isLife() || !teamHelper.checkMember(uhcViewer, team)) {
				continue;
			}

			viewer.sendMessage(msg);
		}
	}

	@Override
	public @NotNull String name() {
		return "team";
	}
}
