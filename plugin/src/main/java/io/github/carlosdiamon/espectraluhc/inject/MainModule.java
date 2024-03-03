package io.github.carlosdiamon.espectraluhc.inject;

import io.github.carlosdiamon.espectraluhc.Core;
import io.github.carlosdiamon.espectraluhc.backup.BackupGameImpl;
import io.github.carlosdiamon.espectraluhc.chapter.ChapterManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.backup.BackupGame;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter.DefaultFormatter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter.MiniFormatter;
import io.github.carlosdiamon.espectraluhc.concurrent.PluginExecutor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.LootManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite.TeamInviteHandle;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.invite.TeamInviteManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.teleport.ScatterManager;
import io.github.carlosdiamon.espectraluhc.inject.submodules.MessageModule;
import io.github.carlosdiamon.espectraluhc.loot.LootManagerImpl;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorageImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.TeamHelper;
import io.github.carlosdiamon.espectraluhc.espectraluhc.rezero.ReviveService;
import io.github.carlosdiamon.espectraluhc.team.UhcTeamStorageImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.inventory.TeamInventoryHandler;
import io.github.carlosdiamon.espectraluhc.team.manager.TeamManagerImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.teleport.LocationService;
import io.github.carlosdiamon.espectraluhc.teleport.ScatterManagerImpl;
import io.github.carlosdiamon.espectraluhc.uhc.UhcManagerImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PropertiesHandler;
import io.github.carlosdiamon.espectraluhc.inject.submodules.UhcModule;
import io.github.carlosdiamon.espectraluhc.inject.util.PathBinder;
import io.github.carlosdiamon.espectraluhc.listener.ListenerManager;
import io.github.carlosdiamon.espectraluhc.lobby.FaweLobby;
import io.github.carlosdiamon.espectraluhc.espectraluhc.lobby.Lobby;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.recipe.RecipeManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.skin.DefaultSkinStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.skin.SkinRestorerStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.skin.SkinStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.UhcTeamStorage;
import io.github.carlosdiamon.espectraluhc.espectraluhc.world.WorldGenerator;
import io.github.carlosdiamon.espectraluhc.espectraluhc.world.WorldManager;
import io.github.carlosdiamon.espectraluhc.team.TeamHelperImpl;
import io.github.carlosdiamon.espectraluhc.recipe.RecipeManagerImpl;
import io.github.carlosdiamon.espectraluhc.rezero.ReviveServiceImpl;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreBoardBuilder;
import io.github.carlosdiamon.espectraluhc.team.inventory.TeamInventoryHandlerImpl;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteHandleImpl;
import io.github.carlosdiamon.espectraluhc.team.invite.TeamInviteManagerImpl;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.manager.TeamManager;
import io.github.carlosdiamon.espectraluhc.espectraluhc.team.monitor.TeamMonitor;
import io.github.carlosdiamon.espectraluhc.espectraluhc.uhc.UhcManager;
import io.github.carlosdiamon.espectraluhc.inject.submodules.ConfigModule;
import io.github.carlosdiamon.espectraluhc.scoreboard.ScoreboardManager;
import io.github.carlosdiamon.espectraluhc.team.monitor.TeamMonitorImpl;
import io.github.carlosdiamon.espectraluhc.teleport.service.EdgesLocationService;
import io.github.carlosdiamon.espectraluhc.teleport.service.ScatterLocationService;
import io.github.carlosdiamon.espectraluhc.world.DefaultWorldGenerator;
import io.github.carlosdiamon.espectraluhc.world.UhcWorld;
import io.github.carlosdiamon.espectraluhc.world.WorldManagerImpl;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.megavex.scoreboardlibrary.api.ScoreboardLibrary;
import net.megavex.scoreboardlibrary.api.exception.NoPacketAdapterAvailableException;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import team.unnamed.inject.AbstractModule;
import team.unnamed.inject.Provides;
import team.unnamed.inject.Singleton;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainModule
	extends AbstractModule {

	private final Core core;

	public MainModule(final Core core) {
		this.core = core;
	}

	@Provides
	@Singleton
	public @NotNull Path path() {
		return core.getDataFolder()
			       .toPath();
	}

	@Provides
	@Singleton
	public @NotNull SkinStorage skinStorage(final Logger logger) {
		final var pluginManager = core.getServer()
			                          .getPluginManager();
		if (pluginManager.isPluginEnabled("SkinsRestorer")) {
			logger.info("[SkinsRestorer] plugin successfully enabled!");
			return new SkinRestorerStorage(logger);
		}
		logger.info("default skin storage enabled! [only-premiun]");
		return new DefaultSkinStorage();
	}

	@Provides
	@Singleton
	public @NotNull PropertiesHandler properties(final Logger logger) {
		final var propHandler = new PropertiesHandler(new File("server.properties"), logger);
		propHandler.load();
		return propHandler;
	}

	@Provides
	@Singleton
	public @NotNull Logger logger() {
		return core.getSLF4JLogger();
	}

	@Provides
	@Singleton
	public @NotNull ComponentLogger componentLog() {
		return core.getComponentLogger();
	}

	@Provides
	@Singleton
	public @Nullable ScoreboardLibrary scoreboardLibrary(final Logger logger) {
		try {
			return ScoreboardLibrary.loadScoreboardLibrary(core);
		} catch (NoPacketAdapterAvailableException exception) {
			logger.error("No packet adapter scoreboard available", exception);
			return null;
		}
	}

	@Provides
	@Singleton
	public @NotNull Executor executor() {
		return Executors.newFixedThreadPool(4);
	}

	@Provides
	@Singleton
	public @NotNull Formatter formatter(final Logger logger) {
		final var pluginManager = core.getServer()
			                          .getPluginManager();

		if (pluginManager.isPluginEnabled("miniplaceholders")) {
			logger.info("[MiniPlaceholders] plugin successfully enabled!");
			return new MiniFormatter();
		}

		logger.warn("No placeholder plugins detected!");
		return new DefaultFormatter();
	}

	@Override
	protected void configure() {
		bind(Plugin.class).toInstance(core);
		final var path = core.getDataFolder().toPath();

		final var binder = PathBinder.create(core.getSLF4JLogger())
			                             .bind("backup", path.resolve("backups"))
																	 .bind("schematic", path.resolve("schematic"))
																	 .bind("data-pack", path.resolve("datapack"))
																	 .bind("loot-table", path.resolve("loot-table"));
		install(binder.build());

		bind(TeamHelper.class).to(TeamHelperImpl.class).singleton();
		bind(UhcPlayerStorage.class).to(UhcPlayerStorageImpl.class).singleton();
		bind(UhcTeamStorage.class).to(UhcTeamStorageImpl.class).singleton();

		install(new ConfigModule());
		install(new MessageModule());

		install(new UhcModule());

		bind(ListenerManager.class).singleton();
		bind(RecipeManager.class).to(RecipeManagerImpl.class).singleton();

		bind(PluginExecutor.class).singleton();

		bind(LootManager.class).to(LootManagerImpl.class).singleton();

		bind(ScatterManager.class).to(ScatterManagerImpl.class).singleton();

		bind(Lobby.class).to(FaweLobby.class).singleton();

		bind(UhcWorld.class).singleton();

		bind(WorldGenerator.class).to(DefaultWorldGenerator.class)
			.singleton();

		bind(UhcWorld.class).singleton();

		multibind(LocationService.class)
			.asList()
			.to(EdgesLocationService.class)
			.to(ScatterLocationService.class);

		bind(TeamInviteManager.class).to(TeamInviteManagerImpl.class)
			.singleton();


		bind(TeamInventoryHandler.class).to(TeamInventoryHandlerImpl.class)
			.singleton();

		bind(TeamInviteHandle.class).to(TeamInviteHandleImpl.class)
			.singleton();

		bind(TeamManager.class).to(TeamManagerImpl.class)
			.singleton();

		bind(TeamMonitor.class).to(TeamMonitorImpl.class)
			.singleton();

		bind(ChapterManager.class).singleton();

		bind(UhcManager.class).to(UhcManagerImpl.class)
			.singleton();

		bind(WorldManager.class).to(WorldManagerImpl.class)
			.singleton();

		bind(ScoreBoardBuilder.class).singleton();

		bind(ScoreboardManager.class).singleton();

		bind(ReviveService.class).to(ReviveServiceImpl.class).singleton();
		bind(BackupGame.class).to(BackupGameImpl.class).singleton();
		install(new LoaderModule());
	}
}
