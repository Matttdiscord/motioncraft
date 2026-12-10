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

public final class MotionConfigIO {
	private static final System.Logger LOGGER = System.getLogger("MotionCraft");
	private static final Gson GSON = new GsonBuilder()
			.setPrettyPrinting()
			.disableHtmlEscaping()
			.create();

	private MotionConfigIO() {
	}

	public static MotionConfig loadOrCreate(Path file) {
		if (!Files.exists(file)) {
			MotionConfig config = MotionConfig.defaults();
			saveQuietly(file, config);
			return config;
		}

		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			MotionConfig config = GSON.fromJson(reader, MotionConfig.class);
			if (config == null) {
				config = MotionConfig.defaults();
			}
			config.normalize();
			return config;
		} catch (IOException | JsonParseException exception) {
			LOGGER.log(System.Logger.Level.WARNING,
					"No se pudo leer " + file + "; se usará la configuración por defecto", exception);
			backup(file);
			MotionConfig config = MotionConfig.defaults();
			saveQuietly(file, config);
			return config;
		}
	}

	public static void save(Path file, MotionConfig config) throws IOException {
		Path parent = file.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			GSON.toJson(config, writer);
			writer.write(System.lineSeparator());
		}
	}

	public static String toJson(MotionConfig config) {
		return GSON.toJson(config);
	}

	public static MotionConfig fromJson(String json) {
		MotionConfig config = GSON.fromJson(json, MotionConfig.class);
		if (config == null) {
			config = MotionConfig.defaults();
		}
		config.normalize();
		return config;
	}

	private static void saveQuietly(Path file, MotionConfig config) {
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
