package io.github.carlosdiamon.espectraluhc.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;

public final class RandomUtil {

	private static final ThreadLocalRandom RANDOM;

	static {
		RANDOM = ThreadLocalRandom.current();
	}

	private RandomUtil() {
		throw new UnsupportedOperationException("This class cannot be instantiated");
	}

	public static int randomInt(
		final int min,
		final int max
	) {
		return RANDOM.nextInt(max - min + 1) + min;
	}

	public static int randomInt(
		final int max
	) {
		if (max == 0) {
			return 0;
		}

		return randomInt(0, max);
	}

	public static int randomSign() {
		return RANDOM.nextBoolean() ? 1 : -1;
	}

	public static @Nullable <M> M randomCollection(@NotNull final Collection<M> collection) {
		final var size = collection.size();
		if (size <= 1) {
			return collection.stream()
				       .findFirst()
				       .orElse(null);
		}

		final var index = randomInt(size - 1);
		final var iterator = collection.iterator();
		M element = null;
		for (int i = 0; i < index; i++) {
			element = iterator.next();
		}
		return element;
	}

	public static @Nullable <M> M randomPrimitiveArray(@NotNull final M[] array) {
		final var size = array.length;
		if (size <= 1) {
			return array[0];
		}

		final var index = randomInt(size - 1);
		return array[index];
	}

	public static int randomInt(final int[] array) {
		final var size = array.length;
		if (size <= 1) {
			return array[0];
		}

		final var index = randomInt(size - 1);
		return array[index];
	}

	public static boolean randomBoolean() {
		return RANDOM.nextBoolean();
	}

}
