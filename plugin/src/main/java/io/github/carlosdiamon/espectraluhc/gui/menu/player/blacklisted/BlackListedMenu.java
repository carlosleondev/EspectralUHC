package io.github.carlosdiamon.espectraluhc.gui.menu.player.blacklisted;

import com.destroystokyo.paper.profile.PlayerProfile;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.PaginatedGui;
import io.github.carlosdiamon.espectraluhc.component.ComponentArgument;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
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
		super("blacklist", "blacklist");
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final PaginatedGui paginated = createPaginatedGui(player);
		filler(paginated, player, previousMenu);

		final var blacklisted = manager.blackListedPlayers();

		for (final var name : blacklisted) {
			final var offlinePlayer = Bukkit.getOfflinePlayer(name);

			final var futureProfile = playerProfileHandler.futurePlayerProfile(offlinePlayer.getUniqueId(), name);
			futureProfile.whenComplete((profile, throwable) -> {
				if (throwable != null) {
					throwable.printStackTrace();
					return;
				}

				final var head = createHead(offlinePlayer.getUniqueId(), profile);
				paginated.addItem(head);
				paginated.update();
			});
			paginated.open(player);
		}
	}

	private @NotNull GuiItem createHead(
		@NotNull final UUID uniqueId,
		@NotNull final PlayerProfile profile
	) {
		final var profileName  = Bukkit.getOfflinePlayer(uniqueId).getName(); // lazy
		final var name = profileName == null || profileName.isEmpty() ? "unknown" : profileName;

		final var resolver = ComponentArgument.resolveObject(name, uniqueId);

		final var item = new ItemStack(Material.PLAYER_HEAD);
		final var meta = (SkullMeta) item.getItemMeta();
		meta.setPlayerProfile(profile);
		item.setItemMeta(meta);

		return ItemBuilder.from(item)
			       .name(displayName("head", resolver))
			       .lore(lore("head", resolver))
			       .asGuiItem();
	}
}
