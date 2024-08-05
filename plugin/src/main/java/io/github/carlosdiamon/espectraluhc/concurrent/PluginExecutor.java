package io.github.carlosdiamon.espectraluhc.concurrent;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;

import java.util.concurrent.Executor;
import java.util.function.Consumer;

// https://github.com/pixeldev/maia
public class PluginExecutor
	implements Executor {

	private static final long NOW_DELAY = 0L;
	private static final long NO_PERIOD = -1L;

	private final Plugin plugin;
	private final BukkitScheduler scheduler;

	@Inject
	public PluginExecutor(final Plugin plugin) {
		this.plugin = plugin;
		this.scheduler = plugin.getServer()
			                 .getScheduler();
	}

	@Override
	public void execute(@NotNull final Runnable command) {
		run(command);
	}

	public void run(@NotNull final Runnable task) {
		scheduler.runTaskLater(plugin, task, NOW_DELAY);
	}

	public void run(@NotNull final Consumer<? super BukkitTask> task) {
		scheduler.runTaskLater(plugin, task, NOW_DELAY);
	}

	public void runAsync(@NotNull final Runnable task) {
		scheduler.runTaskLaterAsynchronously(plugin, task, NOW_DELAY);
	}

	public void runAsync(@NotNull final Consumer<? super BukkitTask> task) {
		scheduler.runTaskLater(plugin, task, NOW_DELAY);
	}

	public void runLater(
		@NotNull final Runnable task,
		final long delay
	) {
		scheduler.runTaskTimer(plugin, task, delay, NO_PERIOD);
	}

	public void runLaterAsync(
		@NotNull final Runnable task,
		final long delay
	) {
		scheduler.runTaskTimerAsynchronously(plugin, task, delay, NO_PERIOD);
	}

	public void runLaterAsync(
		@NotNull final Consumer<? super BukkitTask> task,
		final long delay
	) {
		scheduler.runTaskTimerAsynchronously(plugin, task, delay, NO_PERIOD);
	}

	public void timer(
		@NotNull final Runnable task,
		final long delay, long period
	) {
		scheduler.runTaskTimer(plugin, task, delay, period);
	}

	public void timer(
		@NotNull final Consumer<? super BukkitTask> task,
		final long delay, long period
	) {
		scheduler.runTaskTimer(plugin, task, delay, period);
	}

	public void timerAsync(
		@NotNull final Runnable command,
		final long delay,
		final long period
	) {
		scheduler.runTaskTimerAsynchronously(plugin, command, delay, period);
	}

	public void timerAsync(
		@NotNull final Consumer<? super BukkitTask> task,
		final long delay,
		final long period
	) {
		scheduler.runTaskTimerAsynchronously(plugin, task, delay, period);
	}

}
