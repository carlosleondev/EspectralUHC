package io.github.carlosdiamon.espectraluhc.gui.menu.user;

import dev.triumphteam.gui.guis.BaseGui;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.gui.AbstractMenu;
import io.github.carlosdiamon.espectraluhc.player.config.PlayerConfig;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import io.github.carlosdiamon.espectraluhc.player.UhcPlayerStorage;
import io.github.carlosdiamon.espectraluhc.player.PlayerService;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;


@Singleton
public class UserMenu
	extends AbstractMenu {

	@Inject private UhcPlayerStorage storage;
	@Inject private PlayerService service;
	@Inject private ConfigHandler<PlayerConfig> configHandler;


	public UserMenu() {
		super("player-setting", 3);
	}

	@Override
	public void openInventory(final @NotNull Player reference, final @Nullable BaseGui previousMenu) {
		final var uhcplayer = storage.getPlayer(reference.getUniqueId());

		if (uhcplayer == null) {
			return;
		}

		final var gui = menuProvider.createMenu(this);
		final var itemProvider = menuProvider.createItemStackProvider(keyMenu);
		menuProvider.menuFiller(gui, previousMenu, Material.GRAY_STAINED_GLASS_PANE);

		gui.setItem(11, itemProvider.createGuiItem("fly", action -> service.playerFly(reference, !reference.getAllowFlight())));
		gui.setItem(13, itemProvider.createGuiItem("glint", action -> service.playerGlow(reference, !reference.isFlying())));

		final var config = configHandler.get();
		final var sounds = config.deathSounds();

		gui.setItem(15, itemProvider.collectionBuilder("sound", sounds, config.defaultSound())
			                .action(soundRef -> {
												final var sound = soundRef.sound();
				                if (sound == null) { // pasarlo a un service :V
					                uhcplayer.soundKey(null);
				                } else {
					                final var kyoriSound = Sound.sound(sound, Sound.Source.AMBIENT, 1, 1);

					                reference.playSound(kyoriSound);
					                uhcplayer.soundKey(kyoriSound.name());
				                }
			                })
			                .build()
		);

		gui.open(reference);
	}
}
