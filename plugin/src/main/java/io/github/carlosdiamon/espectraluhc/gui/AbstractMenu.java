package io.github.carlosdiamon.espectraluhc.gui;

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
import io.github.carlosdiamon.espectraluhc.permission.PermissionHelper;
import io.github.carlosdiamon.espectraluhc.util.ChainIterator;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Named;

import java.util.List;
import java.util.function.Consumer;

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

	public GuiItem createItem(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver,
		@Nullable final GuiAction<InventoryClickEvent> action
	) {
		return createItem(keyItem, resolver, 1, action);
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver
	) {
		return createItem(keyItem, resolver, 1, null);
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver,
		final boolean glow,
		@Nullable final GuiAction<InventoryClickEvent> action
	) {
		return createItem(keyItem, resolver, 1, glow, action);
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver,
		final int amount,
		@Nullable final GuiAction<InventoryClickEvent> action
	) {
		return createItem(keyItem, null, resolver, amount, false, action);
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver,
		final int amount,
		final boolean glow,
		@Nullable final GuiAction<InventoryClickEvent> action
	) {
		return createItem(keyItem, null, resolver, amount, glow, action);
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@Nullable final Audience audience,
		@NotNull final TagResolver resolver,
		final int amount,
		final boolean glow,
		@Nullable final GuiAction<InventoryClickEvent> action
	) {
		final var name = displayName(keyItem, audience, resolver);
		final var lore = lore(keyItem, audience, resolver);
		final var material = fileConfig.material(ITEM_MATERIAL_FORMAT.formatted(key, keyItem));

		final var builder = ItemBuilder.from(material);

		if (!name.equals(Component.empty())) {
			builder.name(name);
		}

		if (!lore.isEmpty()) {
			builder.lore(lore);
		}

		builder.glow(glow);
		builder.amount(amount);
		builder.flags(ItemFlag.HIDE_ENCHANTS);
		builder.flags(ItemFlag.HIDE_ATTRIBUTES);
		builder.flags(ItemFlag.HIDE_ITEM_SPECIFICS);

		if (action == null) {
			return builder.asGuiItem();
		}

		return builder.asGuiItem(action);
	}

	public GuiItem createItem(
		@NotNull final String keyItem,
		@Nullable final GuiAction<InventoryClickEvent> action
	) {
		return createItem(keyItem, TagResolver.empty(), action);
	}

	public <T> void createOptionItem(
		@NotNull final BaseGui gui,
		final int slot,
		@NotNull final String keyItem,
		@NotNull final List<T> list,
		@Nullable final T defaultValue,
		@NotNull final Consumer<T> consumer
	) {
		createOptionItem(gui, slot, keyItem, list, defaultValue,
		                 ComponentArgument.resolveObject(defaultValue), consumer
		);
	}

	public <T> void createOptionItem(
		@NotNull final BaseGui gui,
		final int slot,
		@NotNull final String keyItem,
		@NotNull final List<T> list,
		@Nullable final T defaultValue,
		@NotNull final TagResolver resolver,
		@NotNull final Consumer<T> consumer
	) {
		final var chain = new ChainIterator<>(list, defaultValue);
		createOptionItem(gui, slot, keyItem, chain, resolver, consumer);
	}

	public <T> void createOptionItem(
		@NotNull final BaseGui gui,
		final int slot,
		@NotNull final String keyItem,
		@NotNull final ChainIterator<T> chain,
		@NotNull TagResolver resolver,
		@NotNull final Consumer<T> consumer
	) {
		gui.setItem(slot, createItem(keyItem, resolver, action -> {
			final var item = action.getCurrentItem();

			if (item == null || action.isShiftClick()) {
				action.setCancelled(true);
				return;
			}

			final var current = (action.isRightClick()) ?
			                    chain.next() :
			                    chain.previous();
			final var resolverIntern = ComponentArgument.resolveObject(current);

			item.editMeta(meta -> {
				meta.displayName(displayName(keyItem, resolverIntern));
				meta.lore(lore(keyItem, resolverIntern));
			});

			gui.updateItem(slot, item);
			consumer.accept(current);
		}));
	}

	public void createBooleanItem(
		@NotNull final BaseGui gui,
		final int slot,
		@NotNull final String keyItem,
		final boolean defaultValue,
		@NotNull final Consumer<Boolean> consumer
	) {
		final var value = new boolean[1]; // array to be able to change the value ;_;
		value[0] = defaultValue;
		gui.setItem(
			slot,
			createItem(keyItem,
			           ComponentArgument.resolveObject(value[0]),
			           defaultValue,
			           action -> {
				           final var item = action.getCurrentItem();

				           if (item == null || action.isShiftClick()) {
					           action.setCancelled(true);
					           return;
				           }
				           value[0] = !value[0];
				           final var resolver = ComponentArgument.resolveObject(value[0]);

				           item.editMeta(meta -> {
					           meta.displayName(displayName(keyItem, resolver));
					           meta.lore(lore(keyItem, resolver));
					           glowItem(meta, value[0]);
				           });

				           gui.updateItem(slot, item);
				           consumer.accept(value[0]);
			           }));
	}

	public void glowItem(
		@NotNull final ItemMeta meta,
		final boolean glow
	) {
		if (glow) {
			meta.addEnchant(Enchantment.LUCK, 1, true);
		} else {
			meta.removeEnchant(Enchantment.LUCK);
		}
	}

	public void filler(
		@NotNull final PaginatedGui gui,
		@NotNull final Player player,
		@Nullable final BaseGui inventory
	) {
		filler(gui, Material.GREEN_STAINED_GLASS_PANE);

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

	public void filler(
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
		final var title = messageHandler.replacing(player, key + ".name",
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

	public Component menuTittle(@NotNull final Player player) {
		return messageHandler.replacing(player, TITLE_FORMAT.formatted(key));
	}

	public @NotNull Component displayName(
		@NotNull final String keyItem,
		@Nullable final Audience audience,
		@NotNull final TagResolver resolver
	) {
		final var key = ITEM_NAME_FORMAT.formatted(this.key, keyItem);
		return messageHandler.replacing(audience, key, resolver)
			       .decoration(TextDecoration.ITALIC, false);
	}

	public @NotNull Component displayName(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver
	) {
		return displayName(keyItem, null, resolver);
	}

	public @NotNull List<Component> lore(
		@NotNull final String keyItem,
		@Nullable final Audience audience,
		@NotNull final TagResolver resolver
	) {
		final var key = ITEM_LORE_FORMAT.formatted(this.key, keyItem);
		return messageHandler.replacingManyList(audience, key, resolver);
	}

	public @NotNull List<Component> lore(
		@NotNull final String keyItem,
		@NotNull final TagResolver resolver
	) {
		return lore(keyItem, null, resolver);
	}

	public Gui createGui(@NotNull final Player player) {
		return createGui(player, MAX_ROWS);
	}

	public Gui createGui(
		@NotNull final Player player,
		int rows
	) {
		final var gui = Gui.gui()
			                .disableAllInteractions()
			                .type(GuiType.CHEST)
			                .title(menuTittle(player))
			                .rows(Math.min(MAX_ROWS, rows))
			                .create();

		permission(gui);
		return gui;
	}

	public PaginatedGui createPaginatedGui(@NotNull final Player player) {
		final var paginated = Gui.paginated()
			                      .disableAllInteractions()
			                      .title(menuTittle(player))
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
			if (PermissionHelper.hasPermission(reference, permission)) {
				return;
			}
			action.setCancelled(true);
		});
	}
}
