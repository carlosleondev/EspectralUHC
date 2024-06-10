package io.github.carlosdiamon.espectraluhc.util;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;

/**
 * Utility class for URL operations.
 */
public final class URLUtil {

	private static final int[] FINE_RESPONSE = new int[]{200, 201, 202, 302};
	private static final HttpClient httpClient = HttpClient.newHttpClient();

	public static byte[] getResponse(
		@NotNull final String url,
		final long timeoutInMillis,
		final boolean ignore404
	)
		throws IOException, InterruptedException {

		final var request = HttpRequest.newBuilder()
			                    .setHeader("User-Agent", "EspectralUHC")
			                    .timeout(Duration.ofMillis(timeoutInMillis))
			                    .uri(URI.create(url))
			                    .GET()
			                    .build();

		final var response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

		if (response.statusCode() == 404 && ignore404) {
			return new byte[0];
		}

		if (Arrays.binarySearch(FINE_RESPONSE, response.statusCode()) < 0) {
			throw new IOException("Error while mojang uuid request [error code: " + response.statusCode() + "]");
		}

		return response.body();
	}

	public static byte[] getResponse(
		@NotNull final String url,
		final long timeoutInMillis
	) throws IOException, InterruptedException {
		return getResponse(url, timeoutInMillis, true);
	}
	
}
