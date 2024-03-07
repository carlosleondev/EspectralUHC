package io.github.carlosdiamon.espectraluhc.channel;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface ChannelManager {

	void registerChannel(@NonNull final Channel channel);

	void removeChannel(@NonNull final String id);

	@Nullable Channel getChannel(@NonNull final String id);

	@NotNull Collection<Channel> channels();

}
