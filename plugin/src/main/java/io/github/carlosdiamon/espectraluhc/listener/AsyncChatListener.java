package io.github.carlosdiamon.espectraluhc.listener;

import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.permission.PermissionHelper;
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

	@Inject private ConfigHandler<UhcConfig> configHandler;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private UhcTeamStorage teamStorage;
	@Inject private Formatter formatter;

	@EventHandler(priority = EventPriority.LOWEST)
	public void playerChat(final AsyncChatEvent event) {
		final var player = event.getPlayer();
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());
		if (uhcPlayer == null) {
			return;
		}

		final var message = event.signedMessage().message();

		if (uhcPlayer.hasTeam() && uhcPlayer.isTeamChat()) {
			final var team = teamStorage.getTeam(uhcPlayer.teamId());

			if (team == null) {
				return;
			}

			event.setCancelled(true);
			final var resolvers = TagResolver.resolver(
				ComponentArgument.resolve(uhcPlayer),
				ComponentArgument.resolve(team),
				Placeholder.styling("team_color", team.colorKyori()),
				Placeholder.component("message", event.message()));

			final var format = configHandler.get().team().format();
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

		if (PermissionHelper.hasPermission(player, "player.color")) {
			event.message(LegacyComponentSerializer.legacySection().deserialize(message));
		}

	}
}
