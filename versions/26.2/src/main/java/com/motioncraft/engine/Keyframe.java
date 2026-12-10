package com.motioncraft.engine;

import java.util.Objects;

public record Keyframe(float time, Pose pose, Easing easing) {
	public Keyframe {
		Objects.requireNonNull(pose, "pose");
		Objects.requireNonNull(easing, "easing");
		if (time < 0.0f) {
			throw new IllegalArgumentException("El tiempo de un keyframe no puede ser negativo: " + time);
		}
	}
}
