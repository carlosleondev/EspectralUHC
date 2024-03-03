package io.github.carlosdiamon.espectraluhc.concurrent;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

import java.util.concurrent.Executor;

public class PluginExecutor
	implements Executor {

	private static final long NOW_DELAY = 0L;
	private static final long NO_PERIOD = -1L;

	private final Plugin plugin;

	@Inject
	public PluginExecutor(final Plugin plugin) {
		this.plugin = plugin;
	}

	@Override
	public void execute(@NotNull final Runnable command) {
		run(command);
	}

	public int run(@NotNull final Runnable task) {
		return Bukkit.getScheduler()
			       .runTaskLater(plugin, task, NOW_DELAY)
			       .getTaskId();
	}

	public int runAsync(@NotNull final Runnable task) {
		return Bukkit.getScheduler()
			       .runTaskLaterAsynchronously(plugin, task, NOW_DELAY)
			       .getTaskId();
	}

	public int runLater(@NotNull final Runnable task, final long delay) {
		return Bukkit.getScheduler()
			       .runTaskTimer(plugin, task, delay, NO_PERIOD)
			       .getTaskId();
	}

	public int runLaterAsync(@NotNull final Runnable task, final long delay) {
		return Bukkit.getScheduler()
			       .runTaskTimerAsynchronously(plugin, task, delay, NO_PERIOD)
			       .getTaskId();
	}

	public int timer(@NotNull final Runnable task, final long delay, final long period) {
		return Bukkit.getScheduler()
			       .runTaskTimer(plugin, task, delay, period)
			       .getTaskId();
	}

	public int timerAsync(@NotNull final Runnable command, final long delay, final long period) {
		return Bukkit.getScheduler()
			       .runTaskTimerAsynchronously(plugin, command, delay, period)
			       .getTaskId();
	}

	public int bukkitRunnableTimerAsync(
		@NotNull final BukkitRunnable runnable,
		long delay,
		long period
	) {
		return runnable.runTaskTimerAsynchronously(plugin, delay, period)
			       .getTaskId();
	}

	public int bukkitRunnableTimer(
		@NotNull final BukkitRunnable runnable,
		long delay,
		long period
	) {
		return runnable.runTaskTimer(plugin, delay, period)
			       .getTaskId();
	}

}
