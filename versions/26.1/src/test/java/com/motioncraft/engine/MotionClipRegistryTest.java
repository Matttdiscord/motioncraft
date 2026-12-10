package com.motioncraft.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

class MotionClipRegistryTest {
	private static AnimationClip clip(String id, String configId, MotionCategory category) {
		return AnimationClip.builder(id, category, 1.0f, false)
				.configId(configId)
				.keyframe(0.0f, Pose.ZERO)
				.keyframe(1.0f, Pose.builder().pitch(Bone.HEAD, 10.0f).build())
				.build();
	}

	@Test
	void emptyRegistryReturnsDefaults() {
		MotionClipRegistry registry = new MotionClipRegistry();

		assertEquals(MotionClips.defaults(), registry.resolve());
		assertTrue(registry.configIds().isEmpty());
	}

	@Test
	void registeredClipOverridesDefaultById() {
		MotionClipRegistry registry = new MotionClipRegistry();
		AnimationClip custom = clip(MotionClips.WALK, "walk", MotionCategory.MOVEMENT);

		registry.register(custom);

		assertSame(custom, registry.resolve().get(MotionClips.WALK));
		assertTrue(registry.contains(MotionClips.WALK));
	}

	@Test
	void registeredClipIsAddedNextToDefaults() {
		MotionClipRegistry registry = new MotionClipRegistry();
		AnimationClip custom = clip("custom_wave", "custom_wave", MotionCategory.INTERACTION);

		registry.register(custom);

		Map<String, AnimationClip> resolved = registry.resolve();
		assertEquals(MotionClips.defaults().size() + 1, resolved.size());
		assertSame(custom, resolved.get("custom_wave"));
		assertEquals(Set.of("custom_wave"), registry.configIds());
	}

	@Test
	void clearRemovesRegisteredClips() {
		MotionClipRegistry registry = new MotionClipRegistry();
		registry.register(clip("custom_wave", "custom_wave", MotionCategory.INTERACTION));

		registry.clear();

		assertEquals(MotionClips.defaults(), registry.resolve());
		assertFalse(registry.contains("custom_wave"));
	}

	@Test
	void enginePlaysRegisteredClipOnce() {
		AnimationClip custom = clip("custom_wave", "custom_wave", MotionCategory.INTERACTION);
		MotionEngine engine = new MotionEngine(Map.of("custom_wave", custom));
		MotionSettings settings = new MotionSettings(true, false, 1.0f, 1.0f, 0.18f, 48.0f, false,
				Set.of("custom_wave"), Set.of(MotionCategory.INTERACTION));

		assertTrue(engine.playOnce("custom_wave", settings));
		assertEquals("custom_wave", engine.oneShotClipId());
		assertFalse(engine.playOnce("missing", settings));
	}
}
