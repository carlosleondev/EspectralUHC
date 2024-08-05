package io.github.carlosdiamon.espectraluhc.inject;

import io.github.carlosdiamon.espectraluhc.channel.listener.AsyncChatListener;
import io.github.carlosdiamon.espectraluhc.command.*;
import io.github.carlosdiamon.espectraluhc.item.listener.CustomItemListener;
import io.github.carlosdiamon.espectraluhc.loader.*;
import io.github.carlosdiamon.espectraluhc.listener.MobDeathListener;
import io.github.carlosdiamon.espectraluhc.listener.game.BedNerf;
import io.github.carlosdiamon.espectraluhc.listener.game.DimensionActive;
import io.github.carlosdiamon.espectraluhc.listener.game.StrengthNerf;
import io.github.carlosdiamon.espectraluhc.listener.game.TridentDrop;
import io.github.carlosdiamon.espectraluhc.loot.listener.LootListener;
import io.github.carlosdiamon.espectraluhc.player.UhcEventDispatcher;
import io.github.carlosdiamon.espectraluhc.player.listener.PlayerJoinListener;
import io.github.carlosdiamon.espectraluhc.player.listener.PlayerListener;
import io.github.carlosdiamon.espectraluhc.scoreboard.listener.ScoreBoardListener;
import org.bukkit.event.Listener;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.inject.AbstractModule;


public class LoaderModule
	extends AbstractModule {

	@Override
	protected void configure() {

		multibind(Listener.class)
			.asSet()
			.to(UhcEventDispatcher.class)
			.to(MobDeathListener.class)
			.to(LootListener.class)
			.to(PlayerListener.class)
			.to(ScoreBoardListener.class)
			.to(CustomItemListener.class)
			.to(PlayerJoinListener.class)
			.to(BedNerf.class)
			.to(DimensionActive.class)
			.to(StrengthNerf.class)
			.to(TridentDrop.class)
			.to(AsyncChatListener.class);

		multibind(CommandClass.class)
			.asSet()
			.to(TeamCommand.class)
			.to(WorldCommand.class)
			.to(PlayerCommand.class)
			.to(BlacklistCommand.class)
			.to(ReviveCommand.class)
			.to(ChapterCommand.class)
			.to(ChatCommand.class)
			.to(UhcCommand.class)
			.singleton();

		// Loaders
		multibind(Loader.class)
			.asSet()
			.to(GameLoader.class)
			.to(BlackListedLoader.class)
			.to(ChapterLoader.class)
			.to(ChannelLoader.class)
			.to(ScoreBoardLoader.class)
			.to(LootLoader.class)
			.to(ListenerLoader.class)
			.to(ItemLoader.class)
			.to(CommandLoader.class)
			.singleton();
	}
}
