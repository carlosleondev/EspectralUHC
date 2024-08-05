package io.github.carlosdiamon.espectraluhc.command.part;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffect;
import team.unnamed.commandflow.CommandContext;
import team.unnamed.commandflow.annotated.part.PartFactory;
import team.unnamed.commandflow.exception.ArgumentParseException;
import team.unnamed.commandflow.part.ArgumentPart;
import team.unnamed.commandflow.part.CommandPart;
import team.unnamed.commandflow.stack.ArgumentStack;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class PotionEffectPart implements PartFactory {

	@Override
	public CommandPart createPart(final String name, final List<? extends Annotation> list) {
		return new ArgumentPart() {

			@Override
			public List<?> parseValue(
				final CommandContext commandContext,
				final ArgumentStack argumentStack,
				final CommandPart commandPart
			) throws ArgumentParseException {
				final var effect = argumentStack.next();
				final var effectKey = NamespacedKey.fromString(effect.toLowerCase(Locale.ROOT));

				if (effectKey == null) {
					throw new ArgumentParseException(Component.translatable("command.error.type-effect", effect));
				}

				final var type = Registry.POTION_EFFECT_TYPE.get(effectKey);


				if (type != null && argumentStack.hasNext()) {
					final var seconds = argumentStack.nextInt();
					var amplifier = 0;

					if (argumentStack.hasNext()) {
						amplifier = argumentStack.nextInt();
					}

					return Collections.singletonList(new PotionEffect(type, seconds * 20, amplifier));
				}

				throw new ArgumentParseException(Component.translatable("command.error.invalid-args"));
			}

			@Override
			public List<String> getSuggestions(
				final CommandContext commandContext,
				final ArgumentStack stack
			) {
				final var arg = stack.next();
				return Registry.EFFECT.stream()
					      .map(eff -> eff.getKey().getKey())
					      .filter(name -> name.startsWith(arg) || arg.length() == 1)
					      .toList();
			}

			@Override
			public String getName() {
				return name;
			}
		};
	}

}
