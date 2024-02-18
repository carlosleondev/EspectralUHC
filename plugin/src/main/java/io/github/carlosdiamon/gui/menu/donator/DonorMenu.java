package io.github.carlosdiamon.gui.menu.donator;

import io.github.carlosdiamon.espectraluhc.component.decoration.DecorationType;
import io.github.carlosdiamon.espectraluhc.component.handler.MessageHandler;
import io.github.carlosdiamon.espectraluhc.uhc.Stage;
import io.github.carlosdiamon.espectraluhc.uhc.Uhc;
import io.github.carlosdiamon.gui.AbstractMenu;
import io.github.carlosdiamon.lobby.LobbyService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class DonorMenu extends AbstractMenu {

	@Inject private Uhc uhc;
	@Inject private MessageHandler messageHandler;
	@Inject private LobbyService lobbyService;

	public DonorMenu() {
		super("donator", "uhc.vip");
	}

	@Override
	public void create(final @NotNull Player player) {
		final var gui = createGui(player);
		defaultFiller(gui, Material.BLUE_STAINED_GLASS_PANE);
		gui.setItem(20, createItem("fly", action -> {
			if (uhc.stage() != Stage.LOBBY) {
				messageHandler.send(player, "command.error.active-game", DecorationType.ERROR);
				return;
			}
			if (player.hasPermission("uhc.lobby.fly")) {
				player.setAllowFlight(!player.getAllowFlight());
				messageHandler.send(player, "player.fly", DecorationType.SUCCESS);
			} else {
				messageHandler.send(player, "command.error.no-permission", DecorationType.ERROR);
			}
		}));
		gui.setItem(22, createItem("ride", action -> {
			if (uhc.stage() != Stage.LOBBY) {
				messageHandler.send(player, "command.error.active-game", DecorationType.ERROR);
				return;
			}
			lobbyService.toggleRider(player);
		}));
		gui.setItem(24, createItem("glint", action -> {
			final var reference = (Player) action.getWhoClicked();
			if (uhc.stage() != Stage.LOBBY) {
				messageHandler.send(reference, "command.error.active-game", DecorationType.ERROR);
				return;
			}
			lobbyService.toggleGlint(reference);
		}));
		gui.open(player);
	}
}
