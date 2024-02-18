package io.github.carlosdiamon.team.invite;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteData;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteService;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

public class TeamInviteServiceImpl
	implements TeamInviteService {

	private final UUID idTeam;
	private final Cache<UUID, TeamInviteData> cache;
	private final MessageHandler messageHandler;

	public TeamInviteServiceImpl(
		@NotNull final UUID idTeam,
		@NotNull final Executor executor,
		@NotNull final MessageHandler messageHandler
	) {
		this.idTeam = idTeam;
		this.messageHandler = messageHandler;
		this.cache = Caffeine.newBuilder()
			             .expireAfterWrite(1, TimeUnit.MINUTES)
			             .removalListener((key, value, cause) -> {
				             if (!cause.wasEvicted() || !(value instanceof TeamInviteData data)) {
					             return;
				             }
				             final var player = Bukkit.getPlayer(data.invited());
				             final var team = data.team();
				             final var resolver = TagResolver.resolver(
					             ComponentArgument.resolve(team),
					             ComponentArgument.resolveObject(team.name()),
					             Placeholder.styling("team_color", team.color())
				             );
				             if (player != null) {
					             messageHandler.send(
						             player,
						             "team.invite.expired",
						             DecorationType.INFO,
						             resolver);
				             }
			             })
			             .executor(executor)
			             .build();
	}

	@Override
	public void addInvite(@NotNull final TeamInviteData data) {
		cache.put(data.invited(), data);
	}

	@Override
	public void removeInvite(@NotNull final UUID idPlayer) {
		cache.invalidate(idPlayer);
	}

	@Override
	public @Nullable TeamInviteData getInvite(@NotNull final UUID idPlayer) {
		return cache.getIfPresent(idPlayer);
	}

}
