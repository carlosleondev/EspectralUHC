package io.github.carlosdiamon.espectraluhc.gui;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.components.GuiAction;
import dev.triumphteam.gui.components.InteractionModifier;
import dev.triumphteam.gui.components.util.Legacy;
import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.PaginatedGui;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;
import team.unnamed.inject.Singleton;

@Singleton
public final class MenuProvider {

	private static final String TITLE_FORMAT = "%s.title";

	private final Formatter formatter;
	private final FileConfig fileConfig;
	private final ItemStackProvider fillerProvider;

	@Inject
	public MenuProvider(
		final Formatter formatter,
		@Named("file_menu") final FileConfig fileConfig
	) {
		this.formatter = formatter;
		this.fileConfig = fileConfig;
		this.fillerProvider = new ItemStackProvider(
			"filler",
			formatter,
			fileConfig
		);
	}

	public @NotNull Component titleMenu(@NotNull final String keyMenu) {
		return titleMenu(keyMenu, null);
	}

	public @NotNull Component titleMenu(
		@NotNull final String keyMenu,
		@Nullable final TagResolver resolver
	) {
		return formatter.format(fileConfig.key(TITLE_FORMAT.formatted(keyMenu)), resolver);
	}

	public @NotNull Gui createMenu(@NotNull final AbstractMenu abstractMenu) {
		return createMenu(abstractMenu.keyMenu, abstractMenu.getRows());
	}

	public @NotNull PaginatedStorageGui createStorage(
		@NotNull final String keyMenu,
		final int rows
	) {
		return createStorage(keyMenu, null, rows);
	}

	public @NotNull PaginatedStorageGui createStorage(
		@NotNull final String keyMenu,
		@Nullable final TagResolver resolver,
		final int rows
	) {
		return new PaginatedStorageGui(
			rows,
			Legacy.SERIALIZER.serialize(titleMenu(keyMenu, resolver))
		);
	}

	public @NotNull Gui createMenu(
		@NotNull final String keyMenu,
		final int rows
	) {
		return createMenu(keyMenu, null, rows);
	}

	public @NotNull Gui createMenu(
		@NotNull final String keyMenu,
		@Nullable final TagResolver resolver,
		final int rows
	) {
		return new Gui(
			rows,
			Legacy.SERIALIZER.serialize(titleMenu(keyMenu, resolver)),
			InteractionModifier.VALUES
			);
	}

	public @NotNull PaginatedGui createPaginated(@NotNull final AbstractMenu abstractMenu) {
		return createPaginated(abstractMenu.keyMenu, abstractMenu.getRows());
	}

	public @NotNull PaginatedGui createPaginated(
		@NotNull final String keyMenu,
		final int rows
	) {
		return createPaginated(keyMenu, null, rows);
	}

	public @NotNull PaginatedGui createPaginated(
		@NotNull final String keyMenu,
		@Nullable final TagResolver resolver,
		final int rows
	) {
		return new PaginatedGui(
			rows,
			0,
			Legacy.SERIALIZER.serialize(titleMenu(keyMenu, resolver)),
			InteractionModifier.VALUES
		);
	}

	public void borderFiller(
		@NotNull final BaseGui gui,
		@NotNull final Material material
	) {
		final var guiItem = ItemBuilder.from(material)
			                    .name(Component.empty())
			                    .flags(ItemFlag.HIDE_ATTRIBUTES)
			                    .asGuiItem();
		gui.getFiller().fillBorder(guiItem);
	}

	public void bottomFiller(
		@NotNull final BaseGui gui,
		@Nullable final BaseGui previous,
		@NotNull final Material material
	) {
		final var guiItem = ItemBuilder.from(material)
			                    .name(Component.empty())
			                    .flags(ItemFlag.HIDE_ATTRIBUTES)
			                    .asGuiItem();
		gui.getFiller()
			.fillBottom(guiItem);

		gui.setItem(gui.getRows(), 5, actionItem(previous));
	}

	public void menuFiller(
		@NotNull final BaseGui gui,
		@Nullable final BaseGui previous,
		@NotNull final Material material
	) {
		final var guiItem = ItemBuilder.from(material)
			                    .name(Component.empty())
			                    .flags(ItemFlag.HIDE_ATTRIBUTES)
			                    .asGuiItem();

		gui.getFiller()
			.fillBorder(guiItem);

		gui.setItem(gui.getRows(), 5, actionItem(previous));
	}

	public void paginatedFiller(
		@NotNull final BaseGui paginated,
		@Nullable final BaseGui previous,
		@NotNull final Material material
	) {
		borderFiller(paginated, material);

		GuiAction<InventoryClickEvent> leftAction;
		GuiAction<InventoryClickEvent> rightAction;

		if (paginated instanceof PaginatedGui gui) {
			leftAction = action -> gui.previous();
			rightAction = action -> gui.next();
		} else if (paginated instanceof PaginatedStorageGui gui) {
			leftAction = action -> gui.previous();
			rightAction = action -> gui.next();
		} else {
			throw new IllegalArgumentException("Inventory is not compatible with this filler.");
		}

		final var left = fillerProvider.createGuiItem(
			"left",
			leftAction
		);
		final var right = fillerProvider.createGuiItem(
			"right",
			rightAction
		);

		paginated.setItem(paginated.getRows(), 2, left);
		paginated.setItem(paginated.getRows(), 5, actionItem(previous));
		paginated.setItem(paginated.getRows(), 8, right);
	}

	private @NotNull GuiItem actionItem(@Nullable final BaseGui previous) {
		String keyItem;
		TagResolver argument;
		GuiAction<InventoryClickEvent> action;

		if (previous != null) {
			keyItem = "back";
			argument = ComponentArgument.resolveObject(previous.title());
			action = event -> previous.open(event.getView()
				                                .getPlayer());
		} else {
			keyItem = "exit";
			argument = TagResolver.empty();
			action = event -> event.getInventory()
				                  .close();
		}

		return fillerProvider.createGuiItem(
			keyItem,
			argument,
			action
		);
	}

	public @NotNull ItemStackProvider createItemStackProvider(@NotNull final String key) {
		return new ItemStackProvider(key, formatter, fileConfig);
	}
}
