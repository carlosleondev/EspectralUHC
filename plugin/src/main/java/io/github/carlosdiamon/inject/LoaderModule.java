package io.github.carlosdiamon.inject;

import io.github.carlosdiamon.command.ChapterCommand;
import io.github.carlosdiamon.command.PlayerCommand;
import io.github.carlosdiamon.command.ReviveCommand;
import io.github.carlosdiamon.command.TeamCommand;
import io.github.carlosdiamon.command.UhcCommand;
import io.github.carlosdiamon.command.WorldCommand;
import io.github.carlosdiamon.espectraluhc.loader.Loader;
import io.github.carlosdiamon.listener.AsyncChatListener;
import io.github.carlosdiamon.listener.CustomItemListener;
import io.github.carlosdiamon.listener.MobDeathListener;
import io.github.carlosdiamon.listener.game.BedNerf;
import io.github.carlosdiamon.listener.game.DimensionActive;
import io.github.carlosdiamon.listener.game.StrengthNerf;
import io.github.carlosdiamon.listener.game.TridentDrop;
import io.github.carlosdiamon.loader.CommandLoader;
import io.github.carlosdiamon.loader.GameLoader;
import io.github.carlosdiamon.loader.ListenerLoader;
import io.github.carlosdiamon.loader.LootLoader;
import io.github.carlosdiamon.loader.RecipeLoader;
import io.github.carlosdiamon.loot.listener.LootListener;
import io.github.carlosdiamon.player.UhcEventDispatcher;
import io.github.carlosdiamon.player.listener.PlayerJoinListener;
import io.github.carlosdiamon.player.listener.PlayerListener;
import io.github.carlosdiamon.scoreboard.listener.ScoreBoardListener;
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
