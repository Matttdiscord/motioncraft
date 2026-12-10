package com.motioncraft.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.motioncraft.engine.Emote;
import com.motioncraft.engine.MotionCategory;
import com.motioncraft.engine.MotionClipRegistry;
import com.motioncraft.engine.MotionClips;
import com.motioncraft.engine.MotionSettings;

public final class MotionConfig {
	public static final int CURRENT_SCHEMA = 4;
	public static final int MAX_WHEEL_EMOTES = 4;

	private static final List<String> DEFAULT_WHEEL = List.of(
			Emote.WAVE.key(),
			Emote.CLAP.key(),
			Emote.ANGRY.key(),
			Emote.CELEBRATE.key());

	public int schemaVersion = CURRENT_SCHEMA;
	public boolean enabled = true;
	public boolean frameByFrame = true;
	public boolean firstPerson = true;
	public float intensity = 1.0f;
	public float speed = 1.0f;
	public float transitionSeconds = 0.18f;
	public float maxDistance = 48.0f;
	public boolean lod = false;

	public List<String> emoteWheel = new ArrayList<>(DEFAULT_WHEEL);

	public LinkedHashMap<String, Boolean> animations = new LinkedHashMap<>();

	public LinkedHashMap<String, Boolean> categories = new LinkedHashMap<>();

	public static MotionConfig defaults() {
		MotionConfig config = new MotionConfig();
		for (String id : MotionClips.configIds()) {
			config.animations.put(id, true);
		}
		for (String id : MotionClipRegistry.shared().configIds()) {
			config.animations.put(id, true);
		}
		for (MotionCategory category : MotionCategory.values()) {
			config.categories.put(category.key(), true);
		}
		return config;
	}

	public void normalize() {
		int previousSchema = schemaVersion;
		schemaVersion = CURRENT_SCHEMA;
		intensity = clamp(intensity, 0.0f, 2.0f);
		speed = clamp(speed, 0.25f, 3.0f);
		transitionSeconds = clamp(transitionSeconds, 0.0f, 1.0f);
		maxDistance = clamp(maxDistance, 8.0f, 256.0f);

		if (animations == null) {
			animations = new LinkedHashMap<>();
		}
		for (String id : MotionClips.configIds()) {
			animations.putIfAbsent(id, true);
		}
		for (String id : MotionClipRegistry.shared().configIds()) {
			animations.putIfAbsent(id, true);
		}

		if (categories == null) {
			categories = new LinkedHashMap<>();
		}
		for (MotionCategory category : MotionCategory.values()) {
			categories.putIfAbsent(category.key(), true);
		}
		if (previousSchema < 2) {
			for (MotionCategory category : MotionCategory.values()) {
				categories.put(category.key(), true);
			}
		}
		if (previousSchema < 4) {
			emoteWheel = new ArrayList<>(DEFAULT_WHEEL);
		}

		normalizeEmoteWheel();
	}

	private void normalizeEmoteWheel() {
		if (emoteWheel == null) {
			emoteWheel = new ArrayList<>();
		}
		List<String> cleaned = new ArrayList<>();
		for (String key : emoteWheel) {
			Emote emote = Emote.byKey(key);
			if (emote != Emote.NONE && !cleaned.contains(emote.key())) {
				cleaned.add(emote.key());
			}
			if (cleaned.size() >= MAX_WHEEL_EMOTES) {
				break;
			}
		}
		if (cleaned.isEmpty()) {
			cleaned.addAll(DEFAULT_WHEEL);
		}
		emoteWheel = cleaned;
	}

	public List<Emote> wheelEmotes() {
		List<Emote> result = new ArrayList<>();
		if (emoteWheel != null) {
			for (String key : emoteWheel) {
				Emote emote = Emote.byKey(key);
				if (emote != Emote.NONE) {
					result.add(emote);
				}
			}
		}
		return result;
	}

	public boolean emoteInWheel(Emote emote) {
		return emote != null && emote != Emote.NONE && wheelEmotes().contains(emote);
	}

	public boolean toggleEmoteInWheel(Emote emote) {
		if (emote == null || emote == Emote.NONE) {
			return false;
		}
		if (emoteWheel == null) {
			emoteWheel = new ArrayList<>(DEFAULT_WHEEL);
		}
		String key = emote.key();
		if (emoteWheel.contains(key) && emoteWheel.size() <= 1) {
			return false;
		}
		if (emoteWheel.remove(key)) {
			normalizeEmoteWheel();
			return false;
		}
		if (emoteWheel.size() >= MAX_WHEEL_EMOTES) {
			return false;
		}
		emoteWheel.add(key);
		return true;
	}

	public boolean animationEnabled(String id) {
		return animations != null && animations.getOrDefault(id, false);
	}

	public void setAnimationEnabled(String id, boolean value) {
		if (animations == null) {
			animations = new LinkedHashMap<>();
		}
		animations.put(id, value);
	}

	public boolean categoryEnabled(MotionCategory category) {
		return categories != null && categories.getOrDefault(category.key(), false);
	}

	public void setCategoryEnabled(MotionCategory category, boolean value) {
		if (categories == null) {
			categories = new LinkedHashMap<>();
		}
		categories.put(category.key(), value);
	}

	public MotionSettings toSettings() {
		Set<String> enabledClips = animations.entrySet().stream()
				.filter(Map.Entry::getValue)
				.map(Map.Entry::getKey)
				.collect(Collectors.toUnmodifiableSet());

		Set<MotionCategory> enabledCategories = java.util.Arrays.stream(MotionCategory.values())
				.filter(this::categoryEnabled)
				.collect(Collectors.toUnmodifiableSet());

		return new MotionSettings(enabled, frameByFrame, intensity, speed, transitionSeconds, maxDistance, lod,
				enabledClips, enabledCategories);
	}

	private static float clamp(float value, float min, float max) {
		if (!Float.isFinite(value)) {
			return min;
		}
		return Math.max(min, Math.min(max, value));
	}
}
