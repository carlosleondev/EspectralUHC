package io.github.carlosdiamon.espectraluhc.command.part;

import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import team.unnamed.commandflow.CommandContext;
import team.unnamed.commandflow.annotated.part.PartFactory;
import team.unnamed.commandflow.exception.ArgumentParseException;
import team.unnamed.commandflow.part.CommandPart;
import team.unnamed.commandflow.stack.ArgumentStack;
import team.unnamed.inject.Inject;

import java.lang.annotation.Annotation;
import java.util.List;

import static io.github.carlosdiamon.espectraluhc.command.part.UhcPlayerSenderPart.UHC_PLAYER_KEY;

public class UhcTeamSenderPart implements PartFactory {

	private final UhcTeamStorage teamStorage;
	public static final String UHC_TEAM_KEY = "uhc_team";

	@Inject
	public UhcTeamSenderPart(final UhcTeamStorage teamStorage) {
		this.teamStorage = teamStorage;
	}

	@Override
	public CommandPart createPart(final String name, final List<? extends Annotation> modifiers) {
		return new CommandPart() {
			@Override
			public void parse(
				final CommandContext commandContext,
				final ArgumentStack argumentStack,
				@Nullable final CommandPart commandPart
			) throws ArgumentParseException {

				final var uhcPlayer = commandContext.getObject(
					UhcPlayer.class,
					UHC_PLAYER_KEY
				);

				final var teamId = uhcPlayer.teamId();

				if (teamId == null) {
					throw new ArgumentParseException(Component.translatable("team.error.no-team"));
				}

				final var team = teamStorage.getTeam(teamId);

				if (team == null) {
					throw new ArgumentParseException(Component.translatable("team.error.unknown", ComponentUtil.parserObject(teamId)));
				}

				commandContext.setValue(this, team);
				commandContext.setObject(UhcTeam.class, UHC_TEAM_KEY, team);
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}
}
