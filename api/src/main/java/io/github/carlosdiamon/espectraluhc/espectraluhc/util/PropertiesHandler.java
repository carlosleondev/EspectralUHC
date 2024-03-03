package io.github.carlosdiamon.espectraluhc.espectraluhc.util;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class PropertiesHandler {

	private final File file;
	private final Properties properties;
	private final Logger logger;

	public PropertiesHandler(
		@NotNull final File file,
		@NotNull final Logger logger
	) {
		this.file = file;
		this.properties = new Properties();
		this.logger = logger;
	}

	public Properties getProperties() {
		return properties;
	}

	public void setProperty(
		@NotNull final String key,
		@NotNull final String value
	) {
		properties.setProperty(key, value);
		logger.info("[{}] Set property {} to {}", file.getName(), key, value);
	}

	public void setProperty(
		@NotNull final String key,
		@NotNull final Number value
	) {
		properties.setProperty(key, value.toString());
		logger.info("[{}] Set property {} to {}", file.getName(), key, value);
	}

	public String getProperty(
		@NotNull final String key
	) {
		return properties.getProperty(key);
	}

	public void save() {
		try(
			final var fos = new FileOutputStream(file);
			final var osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8)
		) {
			properties.store(osw, "Modify by EspectralUHC ~ " + System.currentTimeMillis() + "ms");
		} catch (IOException e) {
			logger.error("Error saving properties file", e);
		}

	}

	public void load() {
		try(
			final var fis = new FileInputStream(file);
			final var isr = new InputStreamReader(fis, StandardCharsets.UTF_8)
		) {
			properties.load(isr);
		} catch (IOException e) {
			logger.error("Error loading properties file", e);
		}
	}

}
