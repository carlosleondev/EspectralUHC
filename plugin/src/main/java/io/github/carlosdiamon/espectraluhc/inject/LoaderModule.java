package io.github.carlosdiamon.espectraluhc.inject;

import io.github.carlosdiamon.espectraluhc.command.ChapterCommand;
import io.github.carlosdiamon.espectraluhc.command.PlayerCommand;
import io.github.carlosdiamon.espectraluhc.command.ReviveCommand;
import io.github.carlosdiamon.espectraluhc.command.TeamCommand;
import io.github.carlosdiamon.espectraluhc.command.UhcCommand;
import io.github.carlosdiamon.espectraluhc.command.WorldCommand;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loader.Loader;
import io.github.carlosdiamon.espectraluhc.listener.MobDeathListener;
import io.github.carlosdiamon.espectraluhc.listener.game.BedNerf;
import io.github.carlosdiamon.espectraluhc.listener.game.DimensionActive;
import io.github.carlosdiamon.espectraluhc.listener.game.StrengthNerf;
import io.github.carlosdiamon.espectraluhc.listener.game.TridentDrop;
import io.github.carlosdiamon.espectraluhc.loader.CommandLoader;
import io.github.carlosdiamon.espectraluhc.loader.GameLoader;
import io.github.carlosdiamon.espectraluhc.loader.ListenerLoader;
import io.github.carlosdiamon.espectraluhc.loader.LootLoader;
import io.github.carlosdiamon.espectraluhc.loot.listener.LootListener;
import io.github.carlosdiamon.espectraluhc.player.UhcEventDispatcher;
import io.github.carlosdiamon.espectraluhc.player.listener.PlayerJoinListener;
import io.github.carlosdiamon.espectraluhc.player.listener.PlayerListener;
import io.github.carlosdiamon.espectraluhc.scoreboard.listener.ScoreBoardListener;
import io.github.carlosdiamon.espectraluhc.listener.AsyncChatListener;
import io.github.carlosdiamon.espectraluhc.listener.CustomItemListener;
import io.github.carlosdiamon.espectraluhc.loader.RecipeLoader;
import me.fixeddev.commandflow.annotated.CommandClass;
import org.bukkit.event.Listener;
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
			.to(ReviveCommand.class)
			.to(ChapterCommand.class)
			.to(UhcCommand.class);

		// Loaders
		multibind(Loader.class)
			.asSet()
			.to(GameLoader.class)
			.to(LootLoader.class)
			.to(ListenerLoader.class)
			.to(RecipeLoader.class)
			.to(CommandLoader.class);
	}
}
