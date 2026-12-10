package com.motioncraft.engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class AnimationClip {
	private static final float EPSILON = 0.0001f;

	private final String id;
	private final String configId;
	private final MotionCategory category;
	private final float duration;
	private final boolean loop;
	private final boolean phaseLocked;
	private final List<Keyframe> keyframes;

	private AnimationClip(String id, String configId, MotionCategory category, float duration, boolean loop,
			boolean phaseLocked, List<Keyframe> keyframes) {
		this.id = id;
		this.configId = configId;
		this.category = category;
		this.duration = duration;
		this.loop = loop;
		this.phaseLocked = phaseLocked;
		this.keyframes = List.copyOf(keyframes);
	}

	public static Builder builder(String id, MotionCategory category, float duration, boolean loop) {
		return new Builder(id, category, duration, loop);
	}

	public String id() {
		return id;
	}

	public String configId() {
		return configId;
	}

	public MotionCategory category() {
		return category;
	}

	public float duration() {
		return duration;
	}

	public boolean loop() {
		return loop;
	}

	public boolean phaseLocked() {
		return phaseLocked;
	}

	public List<Keyframe> keyframes() {
		return keyframes;
	}

	public Pose sample(double time) {
		double local = time;
		if (loop) {
			local = local % duration;
			if (local < 0.0) {
				local += duration;
			} else if (local == 0.0 && time > 0.0) {
				local = duration;
			}
		} else {
			local = Math.max(0.0, Math.min(duration, local));
		}

		Keyframe first = keyframes.get(0);
		if (local <= first.time()) {
			return first.pose();
		}

		for (int i = 1; i < keyframes.size(); i++) {
			Keyframe next = keyframes.get(i);
			if (local <= next.time()) {
				Keyframe previous = keyframes.get(i - 1);
				float span = next.time() - previous.time();
				if (span <= EPSILON) {
					return next.pose();
				}
				float t = (float) ((local - previous.time()) / span);
				return previous.pose().blend(next.pose(), next.easing().apply(t));
			}
		}

		return keyframes.get(keyframes.size() - 1).pose();
	}

	public static final class Builder {

		private final String id;
		private final MotionCategory category;
		private final float duration;
		private final boolean loop;
		private final List<Keyframe> keyframes = new ArrayList<>();
		private String configId;
		private boolean phaseLocked;

		private Builder(String id, MotionCategory category, float duration, boolean loop) {
			if (id == null || id.isBlank()) {
				throw new IllegalArgumentException("El id del clip no puede estar vacío");
			}
			Objects.requireNonNull(category, "category");
			if (!(duration > 0.0f) || !Float.isFinite(duration)) {
				throw new IllegalArgumentException("La duración debe ser positiva: " + duration);
			}
			this.id = id;
			this.configId = id;
			this.category = category;
			this.duration = duration;
			this.loop = loop;
		}

		public Builder configId(String configId) {
			if (configId == null || configId.isBlank()) {
				throw new IllegalArgumentException("El id de configuración no puede estar vacío");
			}
			this.configId = configId;
			return this;
		}

		public Builder phaseLocked(boolean phaseLocked) {
			this.phaseLocked = phaseLocked;
			return this;
		}

		public Builder keyframe(float time, Pose pose) {
			return keyframe(time, pose, Easing.SINE_IN_OUT);
		}

		public Builder keyframe(float time, Pose pose, Easing easing) {
			if (time > duration + EPSILON) {
				throw new IllegalArgumentException(
						"El keyframe " + time + "s excede la duración " + duration + "s del clip " + id);
			}
			keyframes.add(new Keyframe(time, pose, easing));
			return this;
		}

		public AnimationClip build() {
			if (keyframes.isEmpty()) {
				throw new IllegalStateException("El clip " + id + " no tiene keyframes");
			}
			keyframes.sort(Comparator.comparingDouble(Keyframe::time));
			if (keyframes.get(0).time() > EPSILON) {
				throw new IllegalStateException("El clip " + id + " debe empezar en t=0");
			}
			return new AnimationClip(id, configId, category, duration, loop, phaseLocked, keyframes);
		}
	}
}
