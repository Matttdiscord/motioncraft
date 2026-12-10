package com.motioncraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.motioncraft.engine.AnimationClip;
import com.motioncraft.engine.Bone;
import com.motioncraft.engine.MotionCategory;
import com.motioncraft.engine.MotionClipRegistry;
import com.motioncraft.engine.MotionClips;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CustomAnimationsTest {
	@TempDir
	Path directory;

	@Test
	void loadsSingleClip() throws IOException {
		Files.writeString(directory.resolve("wave.json"), """
				{
					"id": "custom_wave",
					"category": "interaction",
					"duration": 1.0,
					"keyframes": [
						{"time": 0.0, "bones": {"right_arm": {"pitch": 0}}},
						{"time": 0.5, "easing": "linear", "bones": {"right_arm": {"pitch": -90}}},
						{"time": 1.0, "bones": {"right_arm": {"pitch": 0}}}
					]
				}
				""");

		MotionClipRegistry registry = new MotionClipRegistry();
		assertEquals(1, CustomAnimations.load(directory, registry));

		AnimationClip clip = registry.resolve().get("custom_wave");
		assertEquals(MotionCategory.INTERACTION, clip.category());
		assertEquals(1.0f, clip.duration());
		assertEquals(-90.0f, clip.sample(0.5f).pitch(Bone.RIGHT_ARM));
		assertEquals(MotionClips.defaults().size() + 1, registry.resolve().size());
	}

	@Test
	void loadsListAndSkipsInvalidClips() throws IOException {
		Files.writeString(directory.resolve("mixed.json"), """
				{
					"clips": [
						{
							"id": "custom_nod",
							"category": "movement",
							"duration": 0.8,
							"keyframes": [{"time": 0.0, "bones": {"head": {"pitch": 20}}}]
						},
						{
							"id": "custom_broken",
							"duration": 0.8,
							"keyframes": [{"time": 0.0, "bones": {"tail": {"pitch": 20}}}]
						}
					]
				}
				""");

		MotionClipRegistry registry = new MotionClipRegistry();
		assertEquals(1, CustomAnimations.load(directory, registry));

		assertTrue(registry.contains("custom_nod"));
		assertFalse(registry.contains("custom_broken"));
	}

	@Test
	void missingDirectoryLoadsNothing() {
		MotionClipRegistry registry = new MotionClipRegistry();

		assertEquals(0, CustomAnimations.load(directory.resolve("missing"), registry));
		assertEquals(MotionClips.defaults(), registry.resolve());
	}
}
