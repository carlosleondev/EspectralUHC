package io.github.carlosdiamon.listener;

import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import team.unnamed.inject.Inject;

public class AsyncChatListener
	implements Listener {

	private final ConfigHandler<UhcConfig> configHandler;
	private final UhcPlayerStorage playerStorage;
	private final UhcTeamStorage teamStorage;
	private final Formatter formatter;

	@Inject
	public AsyncChatListener(
		final ConfigHandler<UhcConfig> configHandler,
		final UhcPlayerStorage playerStorage,
		final UhcTeamStorage teamStorage,
		final Formatter formatter
	) {
		this.configHandler = configHandler;
		this.playerStorage = playerStorage;
		this.teamStorage = teamStorage;
		this.formatter = formatter;
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void playerChat(final AsyncChatEvent event) {
		final var player = event.getPlayer();
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());
		if (uhcPlayer == null) {
			return;
		}

		final var message = event.signedMessage()
			                    .message();

		if (uhcPlayer.hasTeam() && uhcPlayer.isTeamChat()) {
			event.setCancelled(true);
			final var team = teamStorage.getTeam(uhcPlayer.teamId());

			if (team == null) {
				return;
			}

			final var resolvers = TagResolver.resolver(
				ComponentArgument.resolve(uhcPlayer),
				ComponentArgument.resolve(team),
				Placeholder.styling("team_color", team.color()),
				Placeholder.component("message", event.message()));
			final var format = configHandler.get()
				                   .team()
				                   .format();
			team.members()
				.forEach(member -> {
					final var memberPlayer = member.player();
					if (memberPlayer == null) {
						return;
					}
					memberPlayer.sendMessage(formatter.format(format, player, resolvers));
				});
			return;
		}

		if (player.hasPermission("uhc.chat.color")) {
			event.message(LegacyComponentSerializer.legacySection()
				              .deserialize(message));
		}
	}
}
