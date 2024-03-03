package io.github.carlosdiamon.espectraluhc.cooldown;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;

import java.time.Duration;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;

public class CooldownMapImpl<K> implements CooldownMap<K> {

	private static final long EXTRA_DURATION = 5000;

	private final Duration duration;
	private final LoadingCache<K, Cooldown> cache;

	CooldownMapImpl(final @NotNull Duration duration) {
		this.duration = duration;
		this.cache = Caffeine.newBuilder()
			             .expireAfterWrite(duration.toMillis() + EXTRA_DURATION, TimeUnit.MILLISECONDS)
			             .build(key -> Cooldown.empty());
	}

	@Override
	public @NotNull Cooldown get(@NotNull final K key) {
		return cache.get(key);
	}

	@Override
	public void add(@NotNull final K key) {
		cache.put(key, Cooldown.of(duration));
	}

	@Override
	public void remove(@NotNull final K key) {
		cache.invalidate(key);
	}

	@Override
	public @NotNull Map<K, Cooldown> asMap() {
		return cache.asMap();
	}
}