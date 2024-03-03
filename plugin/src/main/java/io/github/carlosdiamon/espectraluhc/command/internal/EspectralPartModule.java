package io.github.carlosdiamon.espectraluhc.command.internal;

import io.github.carlosdiamon.espectraluhc.command.part.ColorHexPart;
import io.github.carlosdiamon.espectraluhc.command.part.UhcPlayerPart;
import io.github.carlosdiamon.espectraluhc.command.part.UhcPlayerSenderPart;
import io.github.carlosdiamon.espectraluhc.command.part.UhcTeamPart;
import io.github.carlosdiamon.espectraluhc.command.part.UhcTeamSenderPart;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayer;
import me.fixeddev.commandflow.annotated.part.AbstractModule;
import me.fixeddev.commandflow.annotated.part.Key;
import me.fixeddev.commandflow.bukkit.annotation.Sender;
import team.unnamed.inject.InjectAll;

@InjectAll
public class EspectralPartModule extends AbstractModule {

	private UhcPlayerPart uhcPlayerPart;
	private UhcPlayerSenderPart uhcPlayerSenderPart;
	private UhcTeamSenderPart uhcTeamSenderPart;
	private UhcTeamPart uhcTeamPart;
	private ColorHexPart colorHexPart;

	@Override
	public void configure() {
		bindFactory(UhcPlayer.class, uhcPlayerPart);
		bindFactory(UhcTeam.class, uhcTeamPart);
		bindFactory(ColorHex.class, colorHexPart);
		bindFactory(new Key(UhcPlayer.class, Sender.class), uhcPlayerSenderPart);
		bindFactory(new Key(UhcTeam.class, Sender.class), uhcTeamSenderPart);
	}

}
