package io.github.carlosdiamon.espectraluhc.component.resolver;

import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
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

		final var name = member.getName().length() > 15 ? member.getName().substring(0, 15) : member.getName();

		final var memberPlayer = member.getPlayer();

		return Component.text((memberPlayer != null ? (int) memberPlayer.getHealth()+ " " + name : name), NamedTextColor.GRAY);
	}

	private @Nullable OfflinePlayer getMember(@NotNull final Player player, @Nullable final UhcTeam team) {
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
		return Bukkit.getOfflinePlayer(team.members().get(showMember));
	}

}
