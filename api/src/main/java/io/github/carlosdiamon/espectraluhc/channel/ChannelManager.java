package io.github.carlosdiamon.espectraluhc.channel;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface ChannelManager {

	void registerChannel(@NotNull final Channel channel);

	void removeChannel(@NotNull final String id);

	@Nullable Channel getChannel(@NotNull final String id);

	@NotNull Collection<Channel> channels();

}
