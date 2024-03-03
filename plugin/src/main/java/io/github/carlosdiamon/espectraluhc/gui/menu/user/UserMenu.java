package io.github.carlosdiamon.espectraluhc.gui.menu.user;

import io.github.carlosdiamon.espectraluhc.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.config.PlayerConfig;
import io.github.carlosdiamon.espectraluhc.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.player.PlayerService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;


@Singleton
public class UserMenu
	extends AbstractMenu {

	@Inject private UhcPlayerStorage storage;
	@Inject private PlayerService service;
	@Inject private ConfigHandler<PlayerConfig> configHandler;


	public UserMenu() {
		super("player-setting", "espectral.player.menu");
	}

	@Override
	public void create(final @NotNull Player player) {
		final var uhcplayer = storage.getPlayer(player.getUniqueId());
		if (uhcplayer == null) {
			return;
		}

		final var gui = createGui(player);
		filler(gui, Material.BLUE_STAINED_GLASS_PANE);
		gui.setItem(11,
			createItem("fly", action -> service.playerFly(player, !player.getAllowFlight()))
		);
		gui.setItem(13, createItem("ride", action -> service.playerRide(uhcplayer, player, !uhcplayer.isRide())));
		gui.setItem(15, createItem("glint", action -> service.playerGlow(player, !player.isGlowing())));
		final var config = configHandler.get();
		final var sounds = config.deathSounds();
		createOptionItem(gui, 33, "sound", sounds, config.defaultSound(), magicSound -> {

			final var sound = magicSound.sound();

			if (sound == null) { // lazy xd
				uhcplayer.sound(null);
			} else {
				final var kyoriSound = PluginUtil.parseSound(sound.key(), 1, 1);
				player.playSound(kyoriSound);
				uhcplayer.sound(kyoriSound);
			}

		});

		gui.open(player);
	}
}
