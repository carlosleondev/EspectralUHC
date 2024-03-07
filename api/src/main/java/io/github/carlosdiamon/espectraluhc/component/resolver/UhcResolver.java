package io.github.carlosdiamon.espectraluhc.component.resolver;

import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record UhcResolver(
	@NotNull UhcPlayer player,
	@Nullable UhcTeam team,
	@NotNull String deathIcon
) implements TagResolver {

	@Override
	public @Nullable Tag resolve(
		@NotNull final String name,
		@NotNull final ArgumentQueue arguments,
		@NotNull final Context ctx
	) throws ParsingException {
		if (name.equals("player_kills")) {
			return Tag.selfClosingInserting(Component.text(player.kills()));
		}

		return switch (name) {
			case "team_name" -> Tag.preProcessParsed(team != null ?
			                                         team.name() :
			                                         "");
			case "team_icon" -> Tag.preProcessParsed(team != null ?
			                                         team.icon() :
			                                         deathIcon);
			case "team_color" -> Tag.styling(builder -> builder.color(team != null ? team.colorKyori() :NamedTextColor.GRAY));
			case "team_kills" -> Tag.selfClosingInserting(team != null ? Component.text(team.kills()) : Component.text(0));
			case "team_captain" -> Tag.preProcessParsed(team != null && team.captain() != null
			                                            ?
			                                            team.captain()
				                                            .username() :
			                                            "");
			case "team_size" -> Tag.selfClosingInserting(team != null ?
			                                             Component.text(team.members()
				                                                            .size()) :
			                                             Component.text(0));
			case "team_life" -> Tag.selfClosingInserting(team != null ?
			                                             ComponentUtil.parserObject(team.isLife()) :
			                                             Component.empty());
			default -> null;
		};
	}

	@Override
	public boolean has(@NotNull final String name) {
		return name.equals("player_kills")
		       || name.equals("team_name")
		       || name.equals("team_icon")
		       || name.equals("team_color")
		       || name.equals("team_kills")
		       || name.equals("team_captain")
		       || name.equals("team_size")
		       || name.equals("team_life");
	}

}
