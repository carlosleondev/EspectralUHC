package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.config.ConfigHandler;
import io.github.carlosdiamon.espectraluhc.item.CustomItem;
import io.github.carlosdiamon.espectraluhc.item.ItemManager;
import io.github.carlosdiamon.espectraluhc.item.config.CustomItemConfig;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.PotionContents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.slf4j.Logger;
import team.unnamed.inject.InjectAll;

import java.util.List;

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
					final var effects = List.of(new PotionEffect(PotionEffectType.REGENERATION, 20 * 4, 0), new PotionEffect(PotionEffectType.ABSORPTION, 2400, 0));
					final var potion = PotionContents.potionContents()
						                   .addCustomEffects(effects);

					item.setData(DataComponentTypes.POTION_CONTENTS, potion);
					item.editMeta(meta -> {
						meta.setMaxStackSize(1);
						meta.displayName(Component.text("Golden Head", NamedTextColor.GOLD));
					});

					return item;
				})
				.craftItem(cof.goldenHead)
		);

	}

	@Override
	public void unload() {
		manager.clear();
		logger.info("[ItemLoader] Custom items removed.");
	}
}
