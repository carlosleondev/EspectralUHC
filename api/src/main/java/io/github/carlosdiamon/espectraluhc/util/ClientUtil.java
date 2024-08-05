package io.github.carlosdiamon.espectraluhc.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;

/**
 * Utility class for URL operations.
 */
public final class ClientUtil {

	private static final HttpClient httpClient = HttpClient.newHttpClient();

	/**
	 * Sends a GET request to the specified URL with a timeout.
	 *
	 * @param url the URL to send the request to
	 * @param timeoutInMillis the timeout in milliseconds
	 * @return a {@link RequestResult} containing the response data and status code
	 * @throws IOException if an I/O error occurs when sending or receiving
	 * @throws InterruptedException if the operation is interrupted
	 */
	public static RequestResult getResponse(
		@NotNull final String url,
		final long timeoutInMillis
	) throws IOException, InterruptedException {

		final var request = HttpRequest.newBuilder()
			                    .setHeader("User-Agent", "EspectralUHC")
			                    .timeout(Duration.ofMillis(timeoutInMillis))
			                    .uri(URI.create(url))
			                    .GET()
			                    .build();

		final var response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

		return new RequestResult(response.body(), response.statusCode());
	}

	/**
	 * Represents the result of an HTTP request.
	 *
	 * @param data the response data
	 * @param statusCode the response status code
	 */
	public record RequestResult(
		byte[] data,
		int statusCode
	) {

		public @NotNull JsonObject getJsonObject() {
			return JsonParser.parseString(new String(data, StandardCharsets.UTF_8))
				       .getAsJsonObject();
		}
	}
}
