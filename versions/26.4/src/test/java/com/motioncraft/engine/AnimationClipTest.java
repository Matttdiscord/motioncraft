package com.motioncraft.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AnimationClipTest {
	@Test
	void muestreaElKeyframeExacto() {
		Pose start = Pose.builder().pitch(Bone.BODY, 0.0f).build();
		Pose end = Pose.builder().pitch(Bone.BODY, 10.0f).build();
		AnimationClip clip = AnimationClip.builder("test", MotionCategory.MOVEMENT, 1.0f, true)
				.keyframe(0.0f, start, Easing.LINEAR)
				.keyframe(1.0f, end, Easing.LINEAR)
				.build();

		assertEquals(0.0f, clip.sample(0.0).pitch(Bone.BODY), 0.0001f);
		assertEquals(10.0f, clip.sample(1.0).pitch(Bone.BODY), 0.0001f);
	}

	@Test
	void interpolaLinealmenteEntreKeyframes() {
		Pose start = Pose.builder().pitch(Bone.BODY, 0.0f).build();
		Pose end = Pose.builder().pitch(Bone.BODY, 10.0f).build();
		AnimationClip clip = AnimationClip.builder("test", MotionCategory.MOVEMENT, 2.0f, false)
				.keyframe(0.0f, start, Easing.LINEAR)
				.keyframe(2.0f, end, Easing.LINEAR)
				.build();

		assertEquals(5.0f, clip.sample(1.0).pitch(Bone.BODY), 0.0001f);
	}

	@Test
	void envuelveElTiempoEnClipsCiclicos() {
		Pose start = Pose.builder().pitch(Bone.BODY, 0.0f).build();
		Pose end = Pose.builder().pitch(Bone.BODY, 10.0f).build();
		AnimationClip clip = AnimationClip.builder("test", MotionCategory.MOVEMENT, 1.0f, true)
				.keyframe(0.0f, start, Easing.LINEAR)
				.keyframe(1.0f, end, Easing.LINEAR)
				.build();

		assertEquals(clip.sample(0.25).pitch(Bone.BODY), clip.sample(1.25).pitch(Bone.BODY), 0.0001f);
	}

	@Test
	void mantieneElUltimoKeyframeEnClipsNoCiclicos() {
		Pose end = Pose.builder().pitch(Bone.BODY, 10.0f).build();
		AnimationClip clip = AnimationClip.builder("test", MotionCategory.MOVEMENT, 0.5f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.LINEAR)
				.keyframe(0.5f, end, Easing.LINEAR)
				.build();

		assertEquals(10.0f, clip.sample(3.0).pitch(Bone.BODY), 0.0001f);
	}

	@Test
	void rechazaClipsSinKeyframes() {
		assertThrows(IllegalStateException.class, () -> AnimationClip
				.builder("test", MotionCategory.MOVEMENT, 1.0f, true)
				.build());
	}

	@Test
	void rechazaKeyframesFueraDeDuracion() {
		assertThrows(IllegalArgumentException.class, () -> AnimationClip
				.builder("test", MotionCategory.MOVEMENT, 1.0f, true)
				.keyframe(1.5f, Pose.ZERO));
	}

	@Test
	void losClipsIncluidosSonValidos() {
		assertFalse(MotionClips.defaults().isEmpty());
		for (AnimationClip clip : MotionClips.defaults().values()) {
			assertTrue(clip.duration() > 0.0f);
			assertFalse(clip.keyframes().isEmpty());
		}
	}
}
