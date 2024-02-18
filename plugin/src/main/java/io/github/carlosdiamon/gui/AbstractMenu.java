package io.github.carlosdiamon.gui;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.components.GuiAction;
import dev.triumphteam.gui.components.GuiType;
import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.PaginatedGui;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.config.FileConfig;
import io.github.carlosdiamon.espectraluhc.uhc.setting.Setting;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;

public abstract class AbstractMenu
	implements Menu {

	private static final int MAX_ROWS = 6;
	private static final String TITLE_FORMAT = "%s.title";
	private static final String ITEM_FORMAT = "%s.items.%s";
	private static final String ITEM_NAME_FORMAT = ITEM_FORMAT + ".name";
	private static final String ITEM_MATERIAL_FORMAT = ITEM_FORMAT + ".material";
	private static final String ITEM_LORE_FORMAT = ITEM_FORMAT + ".lore";
	private final String key;
	private final String permission;


	@Inject @Named("menu") protected MessageHandler messageHandler;
	@Inject @Named("file_menu") private FileConfig fileConfig;

	public AbstractMenu(@NotNull final String key) {
		this.key = key;
		this.permission = null;
	}

	public AbstractMenu(@NotNull final String key, @NotNull final String permission) {
		this.key = key;
		this.permission = permission;
	}

	public Component getTitle(@NotNull final Player player) {
		return messageHandler.replacing(player, TITLE_FORMAT.formatted(key));
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver,
		@NotNull final GuiAction<InventoryClickEvent> action
	) {
		return createItem(keyItem, resolver, 1, action);
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver,
		final int amount,
		@NotNull final GuiAction<InventoryClickEvent> action
	) {
		final var name = messageHandler.replacing(
			null,
			ITEM_NAME_FORMAT.formatted(key, keyItem),
			resolver);
		final var material = fileConfig.material(ITEM_MATERIAL_FORMAT.formatted(key, keyItem));
		final var lore = messageHandler.replacingManyList(
			null,
			ITEM_LORE_FORMAT.formatted(key, keyItem),
			resolver);

		final var builder = ItemBuilder.from(material);

		if (!name.equals(Component.empty())) {
			builder.name(name.decoration(TextDecoration.ITALIC, false));
		}

		if (!lore.isEmpty()) {
			builder.lore(lore);
		}

		builder.amount(amount);
		builder.flags(ItemFlag.HIDE_ENCHANTS);
		builder.flags(ItemFlag.HIDE_ATTRIBUTES);
		builder.flags(ItemFlag.HIDE_ITEM_SPECIFICS);
		return builder.asGuiItem(action);
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@NotNull final GuiAction<InventoryClickEvent> action
	) {
		return createItem(keyItem, TagResolver.empty(), action);
	}

	public GuiItem createOptionItem(
		@NotNull final String keyItem,
		@NotNull final Setting<?> setting
	) {
		final var resolver = ComponentArgument.resolve(setting);
		return createItem(keyItem, resolver, action -> {
			final var item = action.getCurrentItem();

			if (item == null || !item.hasItemMeta() || action.isShiftClick()) {
				action.setCancelled(true);
				return;
			}

			if (action.isRightClick()) {
				setting.next();
			} else {
				setting.previous();
			}

			final var optionResolver = ComponentArgument.resolve(setting);

			final var player = action.getWhoClicked();

			item.editMeta(meta -> {
				meta.displayName(messageHandler.replacing(player, ITEM_NAME_FORMAT.formatted(key, keyItem),
				                                          optionResolver)
					                 .decoration(TextDecoration.ITALIC, false));
				meta.lore(messageHandler.replacingManyList(
					player,
					ITEM_LORE_FORMAT.formatted(key, keyItem),
					optionResolver)
				);
			});
		});
	}

	public void backFiller(
		@NotNull final PaginatedGui gui,
		@NotNull final Player player,
		@Nullable final BaseGui inventory
	) {
		defaultFiller(gui, Material.GREEN_STAINED_GLASS_PANE);

		gui.setItem(gui.getRows(), 2,
		            ItemBuilder.from(fileConfig.material("menu.left.material"))
			            .name(messageHandler.replacing(player, "menu.left.name"))
			            .asGuiItem(action -> {
				            if (!gui.previous()) {
					            player.playSound(DecorationType.ERROR.sound());
				            }
			            })
		);

		gui.setItem(gui.getRows(), 5, createBackItem(player, inventory));

		gui.setItem(gui.getRows(), 8,
		            ItemBuilder.from(fileConfig.material("menu.right.material"))
			            .name(messageHandler.replacing(player, "menu.right.name"))
			            .asGuiItem(action -> {
				            if (!gui.next()) {
					            player.playSound(DecorationType.ERROR.sound());
				            }
			            })
		);
	}

	public void defaultFiller(
		@NotNull final BaseGui gui,
		@NotNull final Material material
	) {
		gui.getFiller()
			.fillBorder(ItemBuilder.from(material)
				            .name(Component.empty())
				            .model(69)
				            .asGuiItem());
	}

	public GuiItem createBackItem(
		@NotNull final Player player,
		@Nullable final BaseGui inventory
	) {
		var key = inventory == null ?
		          "menu.exit" :
		          "menu.back";
		final var title = messageHandler.replacing(
			player,
			key + ".name",
			Placeholder.component(
				"previous",
				inventory == null ?
				Component.empty() :
				inventory.title()));
		final var material = fileConfig.material(key + ".material");

		return ItemBuilder.from(material)
			       .name(title)
			       .asGuiItem(action -> {
				       if (inventory == null) {
					       player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
					       return;
				       }
				       inventory.open(player);
			       });
	}

	public Gui createGui(@NotNull final Player player) {
		final var gui = Gui.gui()
			                .disableAllInteractions()
			                .type(GuiType.CHEST)
			                .title(getTitle(player))
			                .rows(MAX_ROWS)
			                .create();

		permission(gui);
		return gui;
	}

	public PaginatedGui createPaginatedGui(@NotNull final Player player) {
		final var paginated = Gui.paginated()
			                      .disableAllInteractions()
			                      .title(getTitle(player))
			                      .rows(MAX_ROWS)
			                      .create();
		permission(paginated);
		return paginated;
	}

	public void permission(@NotNull final BaseGui gui) {
		if (permission == null) {
			return;
		}
		gui.setOpenGuiAction(action -> {
			final var reference = action.getPlayer();
			if (reference.hasPermission(permission)) {
				return;
			}
			action.setCancelled(true);
		});
	}
}
