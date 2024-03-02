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

import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

public class TeamInviteServiceImpl
	implements TeamInviteService {

	private final UUID idTeam;
	private final Cache<UUID, TeamInviteData> cache;

	public TeamInviteServiceImpl(
		@NotNull final UUID idTeam,
		@NotNull final Executor executor
	) {
		this.idTeam = idTeam;
		this.cache = Caffeine.newBuilder()
			             .expireAfterWrite(1, TimeUnit.MINUTES)
			             .removalListener((key, value, cause) -> {
										 if (cause.wasEvicted()) {
											 System.out.println("TEST_EXPIRO :v");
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

	@Override
	public @NotNull UUID idTeam() {
		return idTeam;
	}

}
