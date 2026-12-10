package com.motioncraft.engine;

import java.util.Set;

public record MotionSettings(
		boolean enabled,
		boolean frameByFrame,
		float intensity,
		float speed,
		float transitionSeconds,
		float maxDistance,
		boolean lod,
		Set<String> enabledClips,
		Set<MotionCategory> enabledCategories) {
	public MotionSettings {
		intensity = clamp(intensity, 0.0f, 2.0f);
		speed = clamp(speed, 0.25f, 3.0f);
		transitionSeconds = clamp(transitionSeconds, 0.0f, 1.0f);
		maxDistance = clamp(maxDistance, 8.0f, 256.0f);
		enabledClips = enabledClips == null ? Set.of() : Set.copyOf(enabledClips);
		enabledCategories = enabledCategories == null ? Set.of() : Set.copyOf(enabledCategories);
	}

	public static MotionSettings defaults(Set<String> allClips) {
		return new MotionSettings(true, true, 1.0f, 1.0f, 0.18f, 48.0f, false, allClips,
				Set.of(MotionCategory.MOVEMENT));
	}

	public boolean categoryEnabled(MotionCategory category) {
		return enabledCategories.contains(category);
	}

	public boolean clipEnabled(String clipId) {
		return enabledClips.contains(clipId);
	}

	public boolean active(String clipId, MotionCategory category) {
		return enabled && categoryEnabled(category) && clipEnabled(clipId);
	}

	private static float clamp(float value, float min, float max) {
		if (!Float.isFinite(value)) {
			return min;
		}
		return Math.max(min, Math.min(max, value));
	}
}
