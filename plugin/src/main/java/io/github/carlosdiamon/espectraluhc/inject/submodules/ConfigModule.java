package io.github.carlosdiamon.espectraluhc.inject.submodules;

import io.github.carlosdiamon.espectraluhc.Core;
import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.chapter.config.DefaultChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.ColorHex;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import io.github.carlosdiamon.espectraluhc.config.serializer.ColorHexTypeSerializer;
import io.github.carlosdiamon.espectraluhc.config.serializer.ItemDataSerializer;
import io.github.carlosdiamon.espectraluhc.config.serializer.ItemStackTypeSerializer;
import io.github.carlosdiamon.espectraluhc.config.serializer.PotionEffectSerializer;
import io.github.carlosdiamon.espectraluhc.config.serializer.SoundTypeSerializer;
import io.github.carlosdiamon.espectraluhc.item.config.CustomItemConfig;
import io.github.carlosdiamon.espectraluhc.item.data.ItemData;
import io.github.carlosdiamon.espectraluhc.player.config.PlayerConfig;
import io.github.carlosdiamon.espectraluhc.scoreboard.config.BoardConfig;
import io.github.carlosdiamon.espectraluhc.team.config.TeamConfig;
import io.github.carlosdiamon.espectraluhc.uhc.config.UhcConfig;
import io.github.carlosdiamon.espectraluhc.world.config.WorldConfig;
import net.kyori.adventure.sound.Sound;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.slf4j.Logger;
import team.unnamed.inject.AbstractModule;
import team.unnamed.inject.Named;
import team.unnamed.inject.Provides;
import team.unnamed.inject.Singleton;

import java.nio.file.Path;

public class ConfigModule
	extends AbstractModule {

	@Provides
	@Singleton
	public ConfigHandler<BoardConfig> boardConfig(
		final Logger logger,
		final Path path
	) {
		return ConfigHandler.load(logger, path, BoardConfig.class, "scoreboards.conf");
	}

	@Provides
	@Singleton
	public ConfigHandler<PlayerConfig> playerConfig(
		final Logger logger,
		final Path path
	) {
		return ConfigHandler.load(logger, path, PlayerConfig.class, "player.conf");
	}

	@Provides
	@Singleton
	public ConfigHandler<WorldConfig> worldConfig(
		final Logger logger,
		final Path path
	) {
		return ConfigHandler.load(logger, path, WorldConfig.class, "world.conf");
	}

	@Provides
	@Singleton
	public ConfigHandler<ChapterConfig> chapterConfig(
		final Logger logger,
		final Path path
	) {
		return ConfigHandler.load(logger, path, ChapterConfig.class, "chapter.conf",
		                          loader -> loader.shouldCopyDefaults(true)
			                                    .serializers(builder ->
				                                                 builder.register(
					                                                 PotionEffect.class,
					                                                 PotionEffectSerializer.INSTANCE)
			                                    )
			                                    .serializers(builder ->
				                                                 builder.register(
					                                                 Sound.class,
					                                                 SoundTypeSerializer.INSTANCE)
			                                    ));
	}

	@Provides
	@Singleton
	public ConfigHandler<DefaultChapterConfig> defaultChapter(
		final Logger logger,
		final Path path
	) {
		return ConfigHandler.load(
			logger,
			path,
			DefaultChapterConfig.class,
			"default-chapters.conf",
			loader -> loader.shouldCopyDefaults(true)
				          .serializers(builder -> {
					          builder.register(
						          ItemStack.class,
						          ItemStackTypeSerializer.INSTANCE);
										builder.register(
											PotionEffect.class,
											PotionEffectSerializer.INSTANCE
										);
				          }));
	}

	@Provides
	@Singleton
	public ConfigHandler<UhcConfig> uhcConfig(
		final Logger logger,
		final Path path
	) {
		return ConfigHandler.load(logger, path, UhcConfig.class, "uhc.conf",
		                          loader -> loader.shouldCopyDefaults(true)
			                                    .serializers(builder ->
				                                                 builder.register(
					                                                 PotionEffect.class,
					                                                 PotionEffectSerializer.INSTANCE)
			                                    )
			                                    .serializers(builder ->
				                                                 builder.register(
					                                                 Sound.class,
					                                                 SoundTypeSerializer.INSTANCE)
			                                    )
		);
	}

	@Provides
	@Singleton
	public ConfigHandler<TeamConfig> teamConfig(
		final Logger logger,
		final Path path
	) {
		return ConfigHandler.load(logger, path, TeamConfig.class, "teams.conf",
		                          loader -> loader.shouldCopyDefaults(true)
			                                    .serializers(builder ->
				                                                 builder.register(
					                                                 ColorHex.class,
					                                                 ColorHexTypeSerializer.INSTANCE)
			                                    ));
	}

	@Provides
	@Singleton
	public ConfigHandler<CustomItemConfig> itemConfig(
		final Logger logger,
		final Path path
	) {
		return ConfigHandler.load(logger, path, CustomItemConfig.class, "custom-items.conf",
		                          loader -> loader.shouldCopyDefaults(true)
			                                    .serializers(builder -> builder.register(
				                                    ItemData.class,
				                                    ItemDataSerializer.INSTANCE)));
	}

	@Provides
	@Singleton
	public FileConfig config(final Path path, final Logger logger) {
		return FileConfig.load(
			"lang_es.conf",
			Core.class.getResource("/lang_es.conf"),
			path,
			logger
		);
	}

	@Provides
	@Singleton
	@Named("file_menu")
	public FileConfig menuConfig(
		final Path path,
		final Logger logger
	) {
		return FileConfig.load(
			"menu.conf",
			Core.class.getResource("/menu.conf"),
			path,
			logger,
			loader -> loader.shouldCopyDefaults(true)
				          .serializers(builder ->
					                       builder.register(
						                       ItemStack.class,
						                       ItemStackTypeSerializer.INSTANCE)
				          ));
	}
}
