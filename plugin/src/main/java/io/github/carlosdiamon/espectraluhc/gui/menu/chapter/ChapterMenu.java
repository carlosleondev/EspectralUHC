package io.github.carlosdiamon.espectraluhc.gui.menu.chapter;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.stream.IntStream;

@Singleton
public class ChapterMenu
	extends AbstractMenu {

	@Inject private ChapterModifyMenu modifyMenu;
	@Inject private ConfigHandler<ChapterConfig> configHandler;
	@Inject private Uhc uhc;
	@Inject private GameConfigurationData data;

	public ChapterMenu() {
		super("chapter");
	}

	@Override
	public void openInventory(
		@NotNull final Player reference,
		@Nullable final BaseGui previousMenu
	) {
		final var config = configHandler.get();

		final var gui = menuProvider.createMenu(this);
		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);
		menuProvider.menuFiller(gui, previousMenu, Material.GREEN_STAINED_GLASS_PANE);

		final var seconds = config.seconds();

		final var timeItem = itemProvider.collectionBuilder("time", seconds, uhc.durationChapter())
			                     .resolver(second -> ComponentArgument.resolveObject(PluginUtil.formatTime(second)))
			                     .action(uhc::durationChapter)
			                     .build();

		gui.setItem(19, timeItem);

		final var chapters = IntStream.range(1, uhc.finalChapter())
			                     .boxed()
			                     .toList();

		gui.setItem(21, itemProvider.collectionBuilder("pvp", chapters, uhc.pvpChapter())
			                .action(uhc::pvpChapter)
			                .build()
		);

		gui.setItem(23, itemProvider.createGuiItem("chapter-menu", action -> {
			modifyMenu.openInventory(reference, gui);
		}));

		gui.setItem(25, itemProvider.toggleBuilder("draw")
			                .action(data::drawChapter)
			                .build());

		gui.open(reference);
	}
}
