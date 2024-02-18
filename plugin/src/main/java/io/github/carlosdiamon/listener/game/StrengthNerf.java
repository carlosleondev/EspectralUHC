package io.github.carlosdiamon.listener.game;

import io.github.carlosdiamon.uhc.setting.GameSetting;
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

	@Inject private GameSetting setting;
	@EventHandler
	public void nerf(final EntityDamageByEntityEvent event) {
		if (!setting.nerfStrength().value()) {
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
