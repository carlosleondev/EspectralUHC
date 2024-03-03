package io.github.carlosdiamon.espectraluhc.gui.menu.loot;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loot.LootManager;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

public class LootMenu extends AbstractMenu {

	@Inject private GameConfigurationData data;
	@Inject private LootManager lootManager;
	public LootMenu() {
		super("loot", "uhc.host");
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var paginated = createPaginatedGui(player);
		filler(paginated, player, previousMenu);
		createBooleanItem(paginated, 10, "trident-drop", data.tridentDrop(), trident -> data.tridentDrop(trident));
		for (final var loot : lootManager.structures()) {
			paginated.addItem(createItem("loot-table", ComponentArgument.resolveObject(loot.name(), loot.isActive()), action -> {
				loot.active(!loot.isActive());
				final var resolver = ComponentArgument.resolveObject(loot.name(), loot.isActive());
				final var item = action.getCurrentItem();

				if (item == null) {
					return;
				}

				item.editMeta(meta -> {
					meta.displayName(displayName("loot-table", resolver));
					meta.lore(lore("loot-table", resolver));
					glowItem(meta, loot.isActive());
				});
			}));
		}
		paginated.open(player);
	}
}
