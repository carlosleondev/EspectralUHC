package io.github.carlosdiamon.listener.game;

import io.github.carlosdiamon.espectraluhc.util.RandomUtil;
import io.github.carlosdiamon.uhc.setting.GameSetting;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.inventory.ItemStack;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class AppleRate implements Listener {
	@Inject private GameSetting setting;
	private static final int RATE = 40;
	@EventHandler
	public void onLeafDecay(final LeavesDecayEvent event) {
		if (!setting.appleRateEnabled().value()) {
			return;
		}

		if (RandomUtil.randomInt(100) <= RATE) {
			event.getBlock()
				.setType(Material.AIR);
			event.getBlock()
				.getWorld()
				.dropItemNaturally(event.getBlock()
					                   .getLocation(), new ItemStack(
					Material.APPLE));
		}
	}

}
