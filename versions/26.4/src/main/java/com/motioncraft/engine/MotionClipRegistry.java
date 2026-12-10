package com.motioncraft.engine;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class MotionClipRegistry {
	private static final MotionClipRegistry SHARED = new MotionClipRegistry();

	private final Map<String, AnimationClip> custom = new LinkedHashMap<>();

	public static MotionClipRegistry shared() {
		return SHARED;
	}

	public synchronized void register(AnimationClip clip) {
		Objects.requireNonNull(clip, "clip");
		custom.put(clip.id(), clip);
	}

	public synchronized void registerAll(Map<String, AnimationClip> clips) {
		Objects.requireNonNull(clips, "clips");
		custom.putAll(clips);
	}

	public synchronized void clear() {
		custom.clear();
	}

	public synchronized boolean contains(String id) {
		return custom.containsKey(id);
	}

	public synchronized Set<String> configIds() {
		Set<String> ids = new LinkedHashSet<>();
		for (AnimationClip clip : custom.values()) {
			ids.add(clip.configId());
		}
		return Collections.unmodifiableSet(ids);
	}

	public synchronized Map<String, AnimationClip> resolve() {
		Map<String, AnimationClip> merged = new LinkedHashMap<>(MotionClips.defaults());
		merged.putAll(custom);
		return Collections.unmodifiableMap(merged);
	}
}
