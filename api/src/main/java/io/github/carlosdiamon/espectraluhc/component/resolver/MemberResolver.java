package io.github.carlosdiamon.espectraluhc.component.resolver;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MemberResolver {
	private final Map<UUID, Integer> lastMembers;

	public MemberResolver() {
		this.lastMembers = new HashMap<>();
	}

	public @NotNull TagResolver resolve(
		@NotNull final Player player,
		@Nullable final UhcTeam team
	) {
		return Placeholder.component("member_health", getMemberName(player, team));
	}

	private @NotNull Component getMemberName(@NotNull final Player player, @Nullable final UhcTeam team) {
		if (team == null) {
			return Component.text(player.getHealth() + " " + player.getName(), NamedTextColor.GRAY);
		}

		final var member = getMember(player, team);

		if (member == null) {
			return Component.text(player.getHealth() + " " + player.getName(), NamedTextColor.GRAY);
		}

		final var memberPlayer = member.player();

		return Component.text(((memberPlayer == null) ? "0" : memberPlayer.getHealth()) + " " + member.username(), NamedTextColor.GRAY);
	}

	private @Nullable UhcPlayer getMember(@NotNull final Player player, @Nullable final UhcTeam team) {
		if (team == null) {
			return null;
		}

		var showMember = lastMembers.getOrDefault(player.getUniqueId(), -1) + 1;

		if (team.members().isEmpty()) {
			return null;
		}

		if (showMember >= team.members().size()) {
			showMember = 0;
		}

		lastMembers.put(player.getUniqueId(), showMember);
		return team.members().get(showMember);
	}

}
