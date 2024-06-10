package io.github.carlosdiamon.espectraluhc.gui.menu.loot;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.loot.LootManager;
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
		super("loot", "host");
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var paginated = createPaginatedGui(player);
		filler(paginated, player, previousMenu);
		createBooleanItem(paginated, 10, "trident-drop", data.tridentDrop(), trident -> data.tridentDrop(trident));
		for (final var structure : lootManager.structures()) {
			paginated.addItem(createItem("loot-table", ComponentArgument.resolveObject(structure.name(), structure.isActive()), action -> {
				structure.active(!structure.isActive());
				final var resolver = ComponentArgument.resolveObject(structure.name(), structure.isActive());
				final var item = action.getCurrentItem();

				if (item == null) {
					return;
				}

				item.editMeta(meta -> {
					meta.displayName(displayName("loot-table", resolver));
					meta.lore(lore("loot-table", resolver));
					glowItem(meta, structure.isActive());
				});
			}));
		}
		paginated.open(player);
	}
}
