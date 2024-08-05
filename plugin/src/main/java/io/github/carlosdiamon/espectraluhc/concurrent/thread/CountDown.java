package io.github.carlosdiamon.espectraluhc.concurrent.thread;

import io.github.carlosdiamon.espectraluhc.util.ComponentUtil;
import io.github.carlosdiamon.espectraluhc.util.PluginUtil;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.util.function.Consumer;

public class CountDown
	implements Consumer<BukkitTask> {

	private int TIME = 10;
	private final TextColor FINAL_COLOR = TextColor.color(0x1BD3FF);
	private final TextColor INITIAL_COLOR = TextColor.color(0x41FF);
	private final Sound SOUND = PluginUtil.parseSound(
		org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING.key(),
		100,
		0);

	@Override
	public void accept(final BukkitTask task) {
		final var title = ComponentUtil.title(
			Component.text(
				TIME,
				TIME < 4 ?
				FINAL_COLOR :
				INITIAL_COLOR),
			0, 1, 0
		);

		Bukkit.getOnlinePlayers()
			.forEach(player -> {
				player.showTitle(title);

				if (TIME < 4) {
					player.playSound(SOUND);
				}
			});

		TIME--;
		if (TIME <= 0) {
			task.cancel();
		}
	}

}
