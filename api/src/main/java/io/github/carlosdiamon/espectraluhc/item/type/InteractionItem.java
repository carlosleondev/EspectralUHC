package io.github.carlosdiamon.espectraluhc.item.type;

import io.github.carlosdiamon.espectraluhc.config.CustomItemProvider;
import io.github.carlosdiamon.espectraluhc.item.CustomItem;
import io.github.carlosdiamon.espectraluhc.item.action.ItemAction;
import io.github.carlosdiamon.espectraluhc.util.InventoryUtil;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class InteractionItem
	implements CustomItem {

	private final String identifier;
	protected final CustomItemProvider provider;
	private ItemAction action;

	public InteractionItem(
		@NotNull String identifier,
		@NotNull CustomItemProvider provider,
		@Nullable ItemAction action
	) {
		this.identifier = identifier;
		this.provider = provider;
		this.action = action;
	}

	public void addItem(@NotNull final Player player) {
		final var item = provider.build(player);
		item.editMeta(meta -> meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, identifier));

		InventoryUtil.addItemsOrDrop(player, item);
	}


	public ItemAction action() {
		return action;
	}

	public void action(@Nullable final ItemAction action) {
		this.action = action;
	}

	@Override
	public @NotNull String getIdentifier() {
		return identifier;
	}
}
