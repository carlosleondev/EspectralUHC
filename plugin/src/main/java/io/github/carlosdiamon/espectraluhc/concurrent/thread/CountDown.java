package io.github.carlosdiamon.espectraluhc.concurrent.thread;

import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;

public class CountDown
	extends BukkitRunnable {

	private int time = 10;
	private final TextColor FINAL_COLOR = TextColor.color(0x1BD3FF);
	private final TextColor INITIAL_COLOR = TextColor.color(0x41FF);
	private final Title.Times times = Title.Times.times(
		Duration.ofMillis(500),
		Duration.ofSeconds(1),
		Duration.ofMillis(500));
	private final Sound SOUND = Sound.sound(
		org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING,
		Sound.Source.AMBIENT,
		1,
		1);

	@Override
	public void run() {
		final var title = Title.title(Component.text(
			time,
			(time > 3) ?
			INITIAL_COLOR :
			FINAL_COLOR), Component.empty(), times);
		Bukkit.getOnlinePlayers()
			.forEach(player -> {
				player.showTitle(title);

				if (time < 4) {
					player.playSound(SOUND);
				}
			});

		time--;
		if (time <= 0) {
			cancel();
		}
	}
}
