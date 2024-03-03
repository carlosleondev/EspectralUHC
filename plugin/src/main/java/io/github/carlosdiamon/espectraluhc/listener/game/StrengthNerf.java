package io.github.carlosdiamon.espectraluhc.listener.game;

import io.github.carlosdiamon.espectraluhc.uhc.data.GameConfigurationData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffectType;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class StrengthNerf
	implements Listener {

	@Inject private GameConfigurationData data;
	@EventHandler
	public void nerf(final EntityDamageByEntityEvent event) {
		if (!data.nerfStrength()) {
			return;
		}

		if (!(event.getDamager() instanceof Player damager)) {
			return;
		}
		final var strength = damager.getPotionEffect(PotionEffectType.INCREASE_DAMAGE);
		if (strength != null) {
			final var strengthAmplifier = 1 + strength.getAmplifier();
			event.setDamage(event.getDamage() - strengthAmplifier * 1.5);
		}
	}
}
