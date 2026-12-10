package com.motioncraft.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

public final class RelayConfigIO {
	private static final System.Logger LOGGER = System.getLogger("MotionCraft");
	private static final Gson GSON = new GsonBuilder()
			.setPrettyPrinting()
			.disableHtmlEscaping()
			.create();

	private RelayConfigIO() {
	}

	public static RelayConfig loadOrCreate(Path file) {
		if (!Files.exists(file)) {
			RelayConfig config = RelayConfig.defaults();
			saveQuietly(file, config);
			return config;
		}
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			RelayConfig config = GSON.fromJson(reader, RelayConfig.class);
			if (config == null) {
				config = RelayConfig.defaults();
			}
			config.normalize();
			return config;
		} catch (IOException | JsonParseException exception) {
			LOGGER.log(System.Logger.Level.WARNING,
					"No se pudo leer " + file + "; se usará la configuración de relay por defecto", exception);
			backup(file);
			RelayConfig config = RelayConfig.defaults();
			saveQuietly(file, config);
			return config;
		}
	}

	public static void save(Path file, RelayConfig config) throws IOException {
		Path parent = file.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			GSON.toJson(config, writer);
			writer.write(System.lineSeparator());
		}
	}

	public static String toJson(RelayConfig config) {
		return GSON.toJson(config);
	}

	public static RelayConfig fromJson(String json) {
		RelayConfig config;
		try {
			config = GSON.fromJson(json, RelayConfig.class);
		} catch (JsonParseException exception) {
			config = null;
		}
		if (config == null) {
			config = RelayConfig.defaults();
		}
		config.normalize();
		return config;
	}

	private static void saveQuietly(Path file, RelayConfig config) {
		try {
			save(file, config);
		} catch (IOException exception) {
			LOGGER.log(System.Logger.Level.WARNING, "No se pudo guardar " + file, exception);
		}
	}

	private static void backup(Path file) {
		try {
			Path backup = file.resolveSibling(file.getFileName() + ".bak");
			Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException exception) {
			LOGGER.log(System.Logger.Level.WARNING, "No se pudo crear la copia de seguridad de " + file, exception);
		}
	}
}
