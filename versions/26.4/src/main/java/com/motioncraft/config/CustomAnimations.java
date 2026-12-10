package com.motioncraft.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.motioncraft.engine.AnimationClip;
import com.motioncraft.engine.Bone;
import com.motioncraft.engine.Easing;
import com.motioncraft.engine.MotionCategory;
import com.motioncraft.engine.MotionClipRegistry;
import com.motioncraft.engine.Pose;

public final class CustomAnimations {
	private static final System.Logger LOGGER = System.getLogger("MotionCraft");
	private static final Gson GSON = new GsonBuilder().create();

	private CustomAnimations() {
	}

	public static int load(Path directory, MotionClipRegistry registry) {
		Objects.requireNonNull(registry, "registry");
		if (directory == null || !Files.isDirectory(directory)) {
			return 0;
		}

		int loaded = 0;
		try (Stream<Path> entries = Files.list(directory)) {
			List<Path> files = entries
					.filter(Files::isRegularFile)
					.filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
					.sorted()
					.toList();
			for (Path file : files) {
				loaded += loadFile(file, registry);
			}
		} catch (IOException exception) {
			LOGGER.log(System.Logger.Level.WARNING,
					"No se pudo leer la carpeta de animaciones " + directory, exception);
		}
		return loaded;
	}

	private static int loadFile(Path file, MotionClipRegistry registry) {
		JsonElement root;
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			root = JsonParser.parseReader(reader);
		} catch (IOException | JsonParseException exception) {
			LOGGER.log(System.Logger.Level.WARNING, "Animación ignorada: " + file, exception);
			return 0;
		}

		int loaded = 0;
		for (JsonElement element : clipsOf(root)) {
			try {
				registry.register(parseClip(element));
				loaded++;
			} catch (RuntimeException exception) {
				LOGGER.log(System.Logger.Level.WARNING,
						"Clip ignorado en " + file.getFileName() + ": " + exception.getMessage());
			}
		}
		return loaded;
	}

	private static List<JsonElement> clipsOf(JsonElement root) {
		if (root == null || root.isJsonNull()) {
			return List.of();
		}
		if (root.isJsonArray()) {
			List<JsonElement> clips = new ArrayList<>();
			for (JsonElement element : root.getAsJsonArray()) {
				clips.add(element);
			}
			return clips;
		}
		if (root.isJsonObject()) {
			JsonElement clips = root.getAsJsonObject().get("clips");
			if (clips != null) {
				return clipsOf(clips);
			}
			return List.of(root);
		}
		throw new JsonParseException("El archivo debe contener un clip, una lista o un objeto \"clips\"");
	}

	private static AnimationClip parseClip(JsonElement element) {
		if (element == null || !element.isJsonObject()) {
			throw new JsonParseException("Cada clip debe ser un objeto");
		}

		ClipJson json = GSON.fromJson(element, ClipJson.class);
		if (json == null) {
			throw new JsonParseException("Clip vacío");
		}
		if (json.id == null || json.id.isBlank()) {
			throw new JsonParseException("Falta el id del clip");
		}
		if (json.keyframes == null || json.keyframes.isEmpty()) {
			throw new JsonParseException("El clip " + json.id + " no tiene keyframes");
		}

		float duration = json.duration == null ? inferDuration(json.keyframes) : json.duration;
		AnimationClip.Builder builder = AnimationClip.builder(json.id.trim(), category(json.category),
				duration, Boolean.TRUE.equals(json.loop));
		if (json.configId != null && !json.configId.isBlank()) {
			builder.configId(json.configId.trim());
		}
		builder.phaseLocked(Boolean.TRUE.equals(json.phaseLocked));

		for (KeyframeJson frame : json.keyframes) {
			if (frame == null) {
				throw new JsonParseException("Keyframe vacío en el clip " + json.id);
			}
			builder.keyframe(frame.time == null ? 0.0f : frame.time, pose(frame), easing(frame.easing));
		}
		return builder.build();
	}

	private static float inferDuration(List<KeyframeJson> keyframes) {
		float duration = 0.0f;
		for (KeyframeJson frame : keyframes) {
			if (frame != null && frame.time != null) {
				duration = Math.max(duration, frame.time);
			}
		}
		if (duration <= 0.0f) {
			throw new JsonParseException("Indica una duración positiva o keyframes con tiempos");
		}
		return duration;
	}

	private static Pose pose(KeyframeJson frame) {
		Pose.Builder pose = Pose.builder();
		if (frame.bones != null) {
			for (Map.Entry<String, AxisJson> entry : frame.bones.entrySet()) {
				AxisJson axis = entry.getValue();
				if (axis == null) {
					continue;
				}
				Bone bone = bone(entry.getKey());
				if (axis.pitch != null) {
					pose.pitch(bone, axis.pitch);
				}
				if (axis.yaw != null) {
					pose.yaw(bone, axis.yaw);
				}
				if (axis.roll != null) {
					pose.roll(bone, axis.roll);
				}
			}
		}
		if (frame.offset != null) {
			pose.offset(value(frame.offset.x), value(frame.offset.y), value(frame.offset.z));
		}
		return pose.build();
	}

	private static MotionCategory category(String value) {
		if (value == null || value.isBlank()) {
			return MotionCategory.INTERACTION;
		}
		String key = normalize(value);
		for (MotionCategory category : MotionCategory.values()) {
			if (category.key().equals(key)) {
				return category;
			}
		}
		throw new JsonParseException("Categoría desconocida: " + value);
	}

	private static Bone bone(String value) {
		if (value == null) {
			throw new JsonParseException("Hueso vacío");
		}
		return switch (normalize(value)) {
			case "head" -> Bone.HEAD;
			case "body", "torso" -> Bone.BODY;
			case "right_arm", "rightarm" -> Bone.RIGHT_ARM;
			case "left_arm", "leftarm" -> Bone.LEFT_ARM;
			case "right_leg", "rightleg" -> Bone.RIGHT_LEG;
			case "left_leg", "leftleg" -> Bone.LEFT_LEG;
			default -> throw new JsonParseException("Hueso desconocido: " + value);
		};
	}

	private static Easing easing(String value) {
		if (value == null || value.isBlank()) {
			return Easing.SINE_IN_OUT;
		}
		return switch (normalize(value)) {
			case "linear" -> Easing.LINEAR;
			case "sine", "sine_in_out" -> Easing.SINE_IN_OUT;
			case "quad", "quad_in_out" -> Easing.QUAD_IN_OUT;
			case "cubic", "cubic_in_out" -> Easing.CUBIC_IN_OUT;
			default -> throw new JsonParseException("Easing desconocido: " + value);
		};
	}

	private static String normalize(String value) {
		return value.trim().toLowerCase(Locale.ROOT)
				.replace('-', '_')
				.replace(' ', '_');
	}

	private static float value(Float value) {
		return value == null ? 0.0f : value;
	}

	private static final class ClipJson {
		String id;
		String category;
		String configId;
		Float duration;
		Boolean loop;
		Boolean phaseLocked;
		List<KeyframeJson> keyframes;
	}

	private static final class KeyframeJson {
		Float time;
		String easing;
		Map<String, AxisJson> bones;
		OffsetJson offset;
	}

	private static final class AxisJson {
		Float pitch;
		Float yaw;
		Float roll;
	}

	private static final class OffsetJson {
		Float x;
		Float y;
		Float z;
	}
}
