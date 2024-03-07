package io.github.carlosdiamon.espectraluhc.gui.menu.chapter;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.chapter.config.ChapterConfig;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import io.github.carlosdiamon.espectraluhc.util.ChainIterator;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.uhc.GameService;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.stream.IntStream;

@Singleton
public class ChapterMenu extends AbstractMenu {


	@Inject private ChapterModifyMenu modifyMenu;
	@Inject private ConfigHandler<ChapterConfig> configHandler;
	@Inject private Uhc uhc;
	@Inject private GameConfigurationData data;
	@Inject private GameService service;
	public ChapterMenu() {
		super("chapter", "uhc.host");
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}
	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var gui = createGui(player);

		final var config = configHandler.get();
		final var chapters = IntStream.range(1, uhc.finalChapter()).boxed().toList();

		gui.getFiller().fillBottom(ItemBuilder.from(Material.GREEN_STAINED_GLASS_PANE).name(
			Component.empty()).asGuiItem()
		);

		final var chain = new ChainIterator<>(config.seconds(), uhc.durationChapter());

		gui.setItem(6, 5, createBackItem(player, previousMenu));
		gui.setItem(19, createItem("time", ComponentArgument.resolveObject(PluginUtil.formatTime(uhc.durationChapter())), action -> {
			final var item = action.getCurrentItem();

			if (item == null || action.isShiftClick()) { // lazy
				return;
			}
			final var current = (action.isRightClick()) ? chain.next() : chain.previous();
			service.chapterDuration(player, current);

			final var resolverIntern = ComponentArgument.resolveObject(PluginUtil.formatTime(uhc.durationChapter()));

			item.editMeta(meta -> {
				meta.displayName(displayName("time", resolverIntern));
				meta.lore(lore("time", resolverIntern));
			});
			gui.updateItem(19, item);
		}));

		createOptionItem(gui, 21, "pvp", chapters, uhc.pvpChapter(), pvp -> service.chapterPvp(player, pvp));
		gui.setItem(23, createItem("chapter-menu", action -> modifyMenu.create((Player) action.getWhoClicked(), gui)));
		createBooleanItem(gui, 25, "draw", data.drawChapter(), draw -> data.drawChapter(draw));
		gui.open(player);
	}

}
