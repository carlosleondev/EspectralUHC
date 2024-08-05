package io.github.carlosdiamon.espectraluhc.command.internal;

import io.github.carlosdiamon.espectraluhc.command.part.ColorHexPart;
import io.github.carlosdiamon.espectraluhc.command.part.PotionEffectPart;
import io.github.carlosdiamon.espectraluhc.command.part.PotionEffectTypePart;
import io.github.carlosdiamon.espectraluhc.command.part.UhcPlayerPart;
import io.github.carlosdiamon.espectraluhc.command.part.UhcPlayerSenderPart;
import io.github.carlosdiamon.espectraluhc.command.part.UhcTeamPart;
import io.github.carlosdiamon.espectraluhc.command.part.UhcTeamSenderPart;
import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.team.UhcTeam;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayer;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import team.unnamed.commandflow.annotated.annotation.Sender;
import team.unnamed.commandflow.annotated.part.AbstractModule;
import team.unnamed.commandflow.annotated.part.Key;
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
		bindFactory(PotionEffectType.class, new PotionEffectTypePart());
		bindFactory(PotionEffect.class, new PotionEffectPart());
		bindFactory(new Key(UhcPlayer.class, Sender.class), uhcPlayerSenderPart);
		bindFactory(new Key(UhcTeam.class, Sender.class), uhcTeamSenderPart);
	}

}
