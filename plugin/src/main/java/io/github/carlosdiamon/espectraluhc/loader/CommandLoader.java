package io.github.carlosdiamon.espectraluhc.loader;

import io.github.carlosdiamon.espectraluhc.command.internal.CustomDefaultModule;
import io.github.carlosdiamon.espectraluhc.command.internal.CustomTranslationProvider;
import io.github.carlosdiamon.espectraluhc.command.internal.CustomTranslator;
import io.github.carlosdiamon.espectraluhc.command.internal.CustomUsageBuilder;
import io.github.carlosdiamon.espectraluhc.command.internal.EspectralPartModule;
import io.github.carlosdiamon.espectraluhc.espectraluhc.component.formatter.Formatter;
import io.github.carlosdiamon.espectraluhc.espectraluhc.loader.Loader;
import me.fixeddev.commandflow.annotated.AnnotatedCommandTreeBuilderImpl;
import me.fixeddev.commandflow.annotated.CommandClass;
import me.fixeddev.commandflow.annotated.builder.AnnotatedCommandBuilder;
import me.fixeddev.commandflow.annotated.part.PartInjector;
import me.fixeddev.commandflow.bukkit.BukkitCommandManager;
import me.fixeddev.commandflow.bukkit.factory.BukkitModule;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Injector;

import java.util.Set;

public class CommandLoader implements Loader {

	@Inject private CustomTranslationProvider provider;
	@Inject private CustomUsageBuilder usageBuilder;
	@Inject private Formatter formatter;
	@Inject private Injector injector;

	@Inject private EspectralPartModule espectralPartModule;
	@Inject private Set<CommandClass> commands;


	@Override
	public void load() {
		registerCommand(commands);
	}

	private void registerCommand(final Set<CommandClass> commandClasses) {
		final var commandManager= new BukkitCommandManager("uhc");
		commandManager.setTranslator(new CustomTranslator(provider, formatter));
		commandManager.setUsageBuilder(usageBuilder);

		final var partInject = PartInjector.create();
		partInject.install(new CustomDefaultModule());
		partInject.install(new BukkitModule());
		partInject.install(espectralPartModule);

		final var commandBuilder = new AnnotatedCommandTreeBuilderImpl(
			AnnotatedCommandBuilder.create(partInject),
			(clazz, parent) -> this.injector.getInstance(clazz)
		);

		for (final var commandClass : commandClasses) {
			commandManager.registerCommands(commandBuilder.fromClass(commandClass));
		}
	}

}
