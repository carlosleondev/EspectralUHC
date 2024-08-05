package io.github.carlosdiamon.espectraluhc.loader;

import bukkit.BukkitMapCommandManager;
import io.github.carlosdiamon.espectraluhc.command.internal.CustomTranslator;
import io.github.carlosdiamon.espectraluhc.command.internal.CustomUsageBuilder;
import io.github.carlosdiamon.espectraluhc.command.internal.EspectralPartModule;
import org.bukkit.plugin.Plugin;
import team.unnamed.commandflow.annotated.AnnotatedCommandTreeBuilder;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.part.PartInjector;
import team.unnamed.commandflow.annotated.part.defaults.DefaultsModule;
import team.unnamed.commandflow.bukkit.factory.BukkitModule;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Injector;

import java.util.Set;

public class CommandLoader implements Loader {

	@Inject private Plugin plugin;
	@Inject private CustomTranslator translator;
	@Inject private CustomUsageBuilder usageBuilder;
	@Inject private Injector injector;

	@Inject private EspectralPartModule espectralPartModule;
	@Inject private Set<CommandClass> commands;


	@Override
	public void load() {
		final var bukkitCommandManager = new BukkitMapCommandManager(plugin);
		bukkitCommandManager.setTranslator(translator);
		bukkitCommandManager.setUsageBuilder(usageBuilder);

		final var partInject = PartInjector.create();
		partInject.install(new DefaultsModule());
		partInject.install(new BukkitModule());
		partInject.install(espectralPartModule);

		final var commandBuilder = AnnotatedCommandTreeBuilder.create(
			partInject,
			(clazz, parent) -> this.injector.getInstance(clazz)
		);

		for (final var commandClass : commands) {
			bukkitCommandManager.registerCommands(commandBuilder.fromClass(commandClass));
		}
	}


}
