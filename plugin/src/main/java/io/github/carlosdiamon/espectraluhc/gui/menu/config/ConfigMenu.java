package io.github.carlosdiamon.espectraluhc.gui.menu.config;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.gui.menu.team.TeamMenu;
import io.github.carlosdiamon.espectraluhc.uhc.GameService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class ConfigMenu
	extends AbstractMenu {

	@Inject private TeamMenu teamMenu;
	@Inject private GameService gameService;

	private static final Component NOT_IMPLEMENTED = Component.text("No Implement", NamedTextColor.RED);
	public ConfigMenu() {
		super("config", "uhc.host");
	}

	@Override
	public void create(final @NotNull Player player) {
		create(player, null);
	}

	@Override
	public void create(final @NotNull Player player, final @Nullable BaseGui previousMenu) {
		final var gui = createGui(player);
		filler(gui, Material.GREEN_STAINED_GLASS);
		gui.setItem(6, 5, createBackItem(player, previousMenu));
		gui.setItem(
			12,
			createItem(
				"team",
				action -> teamMenu.create((Player) action.getWhoClicked(), gui)));
		gui.setItem(14,
		            createItem(
			            "info",
			            action -> gameService.infoGame(player)));
		gui.setItem(
			29,
			createItem(
				"vanilla",
				action -> action.getWhoClicked()
					          .sendMessage(NOT_IMPLEMENTED)));
		gui.setItem(
			33,
			createItem(
				"music",
				action -> action.getWhoClicked()
					          .sendMessage(NOT_IMPLEMENTED)));

		gui.open(player);
	}
}
