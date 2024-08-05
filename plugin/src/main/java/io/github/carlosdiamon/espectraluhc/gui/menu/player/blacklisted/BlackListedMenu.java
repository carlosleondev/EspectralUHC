package io.github.carlosdiamon.espectraluhc.gui.menu.player.blacklisted;

import com.destroystokyo.paper.profile.PlayerProfile;
import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiItem;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.gui.ItemStackProvider;
import io.github.carlosdiamon.espectraluhc.player.blacklist.BlackListedManager;
import io.github.carlosdiamon.espectraluhc.skin.handler.PlayerProfileHandler;
import org.bukkit.Bukkit;
import org.bukkit.Material;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

import java.util.UUID;

public class BlackListedMenu
	extends AbstractMenu {

	@Inject private BlackListedManager manager;
	@Inject private PlayerProfileHandler playerProfileHandler;

	public BlackListedMenu() {
		super("blacklist");
	}

	@Override
	public void openInventory(final @NotNull Player reference, final @Nullable BaseGui previousMenu) {
		final var paginated = menuProvider.createPaginated(this);
		menuProvider.paginatedFiller(paginated, previousMenu, Material.GRAY_STAINED_GLASS_PANE);
		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);

		for (final var name : manager.blackListedPlayers()) {

			final var offlinePlayer = Bukkit.getOfflinePlayer(name);

			final var futureProfile = playerProfileHandler.getFetchProfile(offlinePlayer.getUniqueId(), name);
			futureProfile.thenAccept(profile -> {
				final var head = createHead(offlinePlayer.getUniqueId(), profile, itemProvider);
				paginated.addItem(head);
				paginated.update();
			});
		}

		paginated.open(reference);
	}

	private @NotNull GuiItem createHead(
		@NotNull final UUID uniqueId,
		@NotNull final PlayerProfile profile,
		@NotNull final ItemStackProvider itemProvider
	) {
		final var profileName  = Bukkit.getOfflinePlayer(uniqueId).getName(); // lazy
		final var name = profileName == null || profileName.isEmpty() ? "unknown" : profileName;

		final var resolver = ComponentArgument.resolveObject(name, uniqueId);

		final var item = new ItemStack(Material.PLAYER_HEAD);
		final var meta = (SkullMeta) item.getItemMeta();
		meta.setPlayerProfile(profile);
		meta.displayName(itemProvider.getDisplayName("head", resolver));
		meta.lore(itemProvider.getLore("head", resolver));
		item.setItemMeta(meta);

		return new GuiItem(item);
	}
}
