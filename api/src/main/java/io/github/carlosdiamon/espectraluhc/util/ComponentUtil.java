package io.github.carlosdiamon.espectraluhc.util;

import io.github.carlosdiamon.espectraluhc.component.CustomNameClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.ArrayList;

public final class ComponentUtil {

	private ComponentUtil() {
		throw new UnsupportedOperationException("This class cannot be instantiated");
	}

	public static @NotNull Component join(
		@NotNull final String delimiter,
		@NotNull final Iterable<? extends Component> components
	) {
		Component result = Component.empty();
		final var delimiterComponent = Component.text(delimiter);

		for (final var comp : components) {
			if (result.equals(Component.empty())) {
				result = comp;
				continue;
			}
			result = result.append(delimiterComponent).append(comp);
		}

		return result;
	}

	public static @NotNull Component join(
		@NotNull final String prefixLimiter,
		@NotNull final String suffixLimiter,
		@NotNull final Iterable<? extends Component> components
	) {
		Component result = Component.empty();
		final var prefixLimiterComponent = Component.text(prefixLimiter);
		final var suffixLimiterComponent = Component.text(suffixLimiter);

		for (final var comp : components) {
			if (result.equals(Component.empty())) {
				result = comp;
				continue;
			}
			result = result.append(prefixLimiterComponent).append(comp).append(suffixLimiterComponent);
		}

		return result;
	}

	public static Component parserObject(Object obj) {

		if (obj == null) {
			return Component.empty();
		}

		if (obj instanceof Component comp) {
			return comp;
		} else if (obj instanceof Number num) {
			return Component.text(num.toString());
		} else if (obj instanceof String str) {
			return Component.text(str);
		} else if (obj instanceof Boolean bool) {
			return bool ? Component.text("true", NamedTextColor.GREEN)
			            : Component.text("false", NamedTextColor.RED);
		} else if (obj instanceof Iterable<?> iter) {
			final var list = new ArrayList<Component>();
			iter.forEach(o -> list.add(parserObject(o)));
			return ComponentUtil.join(", ", list);
		} else if (obj instanceof CustomNameClass cc) {
			return Component.text(cc.name());
		}

		return Component.text(obj.toString());
	}

	public static @NotNull Title.Times titleDuration(
		@NotNull final TemporalUnit unit,
		final long fadeIn,
		final long stay,
		final long fadeOut
	) {
		return Title.Times.times(
			Duration.of(fadeIn, unit),
			Duration.of(stay, unit),
			Duration.of(fadeOut, unit)
		);
	}

	public static @NotNull Title.Times titleDuration(
		final long fadeIn,
		final long stay,
		final long fadeOut
	) {
		return titleDuration(ChronoUnit.SECONDS, fadeIn, stay, fadeOut);
	}
}