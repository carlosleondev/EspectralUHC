package io.github.carlosdiamon.espectraluhc.loader;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.item.CustomItem;
import io.github.carlosdiamon.espectraluhc.item.CustomItemBuilder;
import io.github.carlosdiamon.espectraluhc.item.ItemManager;
import io.github.carlosdiamon.espectraluhc.item.config.CustomItemConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.slf4j.Logger;
import team.unnamed.inject.InjectAll;

@InjectAll
public class ItemLoader
	implements Loader {

	private ConfigHandler<CustomItemConfig> config; // TEST

	private ItemManager manager;
	private Logger logger;

	@Override
	public void load() {
		logger.info("[ItemLoader] Custom items loaded.");

		final var cof = config.get();

		manager.addItem(
			CustomItem.builder("golden_head")
				.setProvider(ignore -> {
					final var item = new ItemStack(Material.GOLDEN_APPLE);
					item.editMeta(meta -> {
						meta.setMaxStackSize(1);
						meta.displayName(Component.text("TEST", NamedTextColor.RED));
						final var food = meta.getFood();

						food.addEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 1), 1);

					});
					return item;
				})
				.setAction((player, type) -> player.sendMessage("test"))
				.craftItem(cof.goldenHead)
		);

	}

	@Override
	public void unload() {
		manager.clear();
		logger.info("[ItemLoader] Custom items removed.");
	}
}
