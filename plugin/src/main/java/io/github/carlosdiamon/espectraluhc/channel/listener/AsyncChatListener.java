package io.github.carlosdiamon.espectraluhc.channel.listener;

import io.github.carlosdiamon.espectraluhc.channel.ChannelManager;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import team.unnamed.inject.Inject;

public class AsyncChatListener implements Listener {

	@Inject private ChannelManager manager;
	@Inject private PluginExecutor pluginExecutor;
	@Inject private UhcPlayerStorage playerStorage;
	@Inject private MessageHandler messageHandler;

	@EventHandler(priority = EventPriority.HIGH)
	public void onChat(final AsyncChatEvent event) {
		if (event.isAsynchronous()) {
			handlerChat(event);
		} else {
			pluginExecutor.runAsync(() -> handlerChat(event));
		}

	}

	private void handlerChat(final AsyncChatEvent event) {
		final var player = event.getPlayer();
		final var uhcPlayer = playerStorage.getPlayer(player.getUniqueId());

		if (uhcPlayer == null) {
			return;
		}

		final var channelId = uhcPlayer.channel();

		if ("global".equals(channelId)) {
			if (!(uhcPlayer.isLife() || PermissionHelper.hasPermission(player, "chat.bypass"))) {
				event.setCancelled(true);
				messageHandler.send(player, "channel.error.global", DecorationType.ERROR);
			}
			return;
		}

		event.setCancelled(true);
		final var channel = manager.getChannel(channelId);

		if (channel == null) { // It should not happen
			uhcPlayer.channel("global");
			messageHandler.send(player, "channel.error.unknown", DecorationType.ERROR, ComponentArgument.resolveObject(uhcPlayer.channel()));
			return;
		}

		if (channel.hasPermission(player)) {
			channel.send(player, event.message());
		} else {
			messageHandler.send(player, "channel.error.no-permission", DecorationType.ERROR, ComponentArgument.resolveObject(uhcPlayer.channel()));
		}

	}
}
