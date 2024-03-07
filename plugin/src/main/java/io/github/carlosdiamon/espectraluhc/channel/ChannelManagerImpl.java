package io.github.carlosdiamon.espectraluhc.channel;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import team.unnamed.inject.Inject;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class ChannelManagerImpl implements ChannelManager {

	private final Map<String, Channel> channels;
	@Inject private Logger logger;

	public ChannelManagerImpl() {
		channels = new HashMap<>();
	}

	@Override
	public void registerChannel(final @NonNull Channel channel) {
		if (channels.containsKey(channel.name())) {
			logger.warn("[ChannelManager] Channel with id {} already exists.", channel.name());
			return;
		}
		channels.put(channel.name(), channel);
		logger.info("[ChannelManager] Channel with id {} has been added.", channel.name());
	}

	@Override
	public void removeChannel(final @NonNull String id) {
		if (!channels.containsKey(id)) {
			logger.warn("[ChannelManager] Channel with id {} does not exist.", id);
			return;
		}
		channels.remove(id);
		logger.info("[ChannelManager] Channel with id {} has been removed.", id);
	}

	@Override
	public @Nullable Channel getChannel(final @NonNull String id) {
		return channels.get(id);
	}

	@Override
	public @NotNull Collection<Channel> channels() {
		return channels.values();
	}

}
