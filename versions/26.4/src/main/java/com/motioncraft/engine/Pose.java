package com.motioncraft.engine;

public final class Pose {
	private static final int AXES = 3;
	private static final int SIZE = Bone.values().length * AXES;
	private static final float MAX_OFFSET_UNITS = 3.0f;
	private static final float EPSILON = 0.0001f;

	public static final Pose ZERO = new Pose(new float[SIZE], 0.0f, 0.0f, 0.0f);

	private final float[] rotations;
	private final float offsetX;
	private final float offsetY;
	private final float offsetZ;

	private Pose(float[] rotations, float offsetX, float offsetY, float offsetZ) {
		this.rotations = rotations;
		this.offsetX = offsetX;
		this.offsetY = offsetY;
		this.offsetZ = offsetZ;
	}

	public static Builder builder() {
		return new Builder();
	}

	public float pitch(Bone bone) {
		return rotations[index(bone, 0)];
	}

	public float yaw(Bone bone) {
		return rotations[index(bone, 1)];
	}

	public float roll(Bone bone) {
		return rotations[index(bone, 2)];
	}

	public float offsetX() {
		return offsetX;
	}

	public float offsetY() {
		return offsetY;
	}

	public float offsetZ() {
		return offsetZ;
	}

	public Pose add(Pose other) {
		float[] result = new float[SIZE];
		for (int i = 0; i < SIZE; i++) {
			result[i] = rotations[i] + other.rotations[i];
		}
		return new Pose(result, offsetX + other.offsetX, offsetY + other.offsetY, offsetZ + other.offsetZ);
	}

	public Pose scale(float factor) {
		if (factor == 1.0f) {
			return this;
		}
		float[] result = new float[SIZE];
		for (int i = 0; i < SIZE; i++) {
			result[i] = rotations[i] * factor;
		}
		return new Pose(result, offsetX * factor, offsetY * factor, offsetZ * factor);
	}

	public Pose mirrored() {
		float[] result = new float[SIZE];
		for (Bone bone : Bone.values()) {
			Bone target = switch (bone) {
				case LEFT_ARM -> Bone.RIGHT_ARM;
				case RIGHT_ARM -> Bone.LEFT_ARM;
				case LEFT_LEG -> Bone.RIGHT_LEG;
				case RIGHT_LEG -> Bone.LEFT_LEG;
				default -> bone;
			};
			result[index(target, 0)] = rotations[index(bone, 0)];
			result[index(target, 1)] = -rotations[index(bone, 1)];
			result[index(target, 2)] = -rotations[index(bone, 2)];
		}
		return new Pose(result, -offsetX, offsetY, offsetZ);
	}

	public Pose blend(Pose other, float t) {
		float clamped = clamp(t, 0.0f, 1.0f);
		if (clamped <= 0.0f) {
			return this;
		}
		if (clamped >= 1.0f) {
			return other;
		}
		float[] result = new float[SIZE];
		for (int i = 0; i < SIZE; i++) {
			result[i] = rotations[i] + (other.rotations[i] - rotations[i]) * clamped;
		}
		return new Pose(result,
				offsetX + (other.offsetX - offsetX) * clamped,
				offsetY + (other.offsetY - offsetY) * clamped,
				offsetZ + (other.offsetZ - offsetZ) * clamped);
	}

	public Pose clamped(float maxAbs) {
		return clamped(maxAbs, MAX_OFFSET_UNITS);
	}

	public Pose clamped(float maxRotationDegrees, float maxOffsetUnits) {
		float[] result = new float[SIZE];
		for (int i = 0; i < SIZE; i++) {
			result[i] = clamp(rotations[i], -maxRotationDegrees, maxRotationDegrees);
		}
		return new Pose(result,
				clamp(offsetX, -maxOffsetUnits, maxOffsetUnits),
				clamp(offsetY, -maxOffsetUnits, maxOffsetUnits),
				clamp(offsetZ, -maxOffsetUnits, maxOffsetUnits));
	}

	public Pose clampedWithArms(float maxRotationDegrees, float maxArmRotationDegrees) {
		return clampedWithArms(maxRotationDegrees, maxArmRotationDegrees, MAX_OFFSET_UNITS);
	}

	public Pose clampedWithArms(float maxRotationDegrees, float maxArmRotationDegrees,
			float maxOffsetUnits) {
		float[] result = new float[SIZE];
		for (Bone bone : Bone.values()) {
			float limit = bone == Bone.RIGHT_ARM || bone == Bone.LEFT_ARM
					? maxArmRotationDegrees
					: maxRotationDegrees;
			for (int axis = 0; axis < AXES; axis++) {
				int i = index(bone, axis);
				result[i] = clamp(rotations[i], -limit, limit);
			}
		}
		return new Pose(result,
				clamp(offsetX, -maxOffsetUnits, maxOffsetUnits),
				clamp(offsetY, -maxOffsetUnits, maxOffsetUnits),
				clamp(offsetZ, -maxOffsetUnits, maxOffsetUnits));
	}

	public boolean isZero() {
		for (float rotation : rotations) {
			if (Math.abs(rotation) > EPSILON) {
				return false;
			}
		}
		return Math.abs(offsetX) <= EPSILON && Math.abs(offsetY) <= EPSILON && Math.abs(offsetZ) <= EPSILON;
	}

	private static int index(Bone bone, int axis) {
		return bone.ordinal() * AXES + axis;
	}

	private static float clamp(float value, float min, float max) {
		return Math.max(min, Math.min(max, value));
	}

	public static final class Builder {

		private final float[] rotations = new float[SIZE];
		private float offsetX;
		private float offsetY;
		private float offsetZ;

		private Builder() {
		}

		public Builder pitch(Bone bone, float degrees) {
			rotations[index(bone, 0)] = degrees;
			return this;
		}

		public Builder yaw(Bone bone, float degrees) {
			rotations[index(bone, 1)] = degrees;
			return this;
		}

		public Builder roll(Bone bone, float degrees) {
			rotations[index(bone, 2)] = degrees;
			return this;
		}

		public Builder offset(float x, float y, float z) {
			this.offsetX = x;
			this.offsetY = y;
			this.offsetZ = z;
			return this;
		}

		public Pose build() {
			return new Pose(rotations.clone(), offsetX, offsetY, offsetZ);
		}
	}
}
