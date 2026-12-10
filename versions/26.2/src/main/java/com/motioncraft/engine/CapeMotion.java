package com.motioncraft.engine;

public final class CapeMotion {
	private static final float MAX_OFFSET_DEGREES = 14.0f;

	private CapeMotion() {
	}

	public record Offsets(float flap, float lean, float lean2) {
		public static final Offsets ZERO = new Offsets(0.0f, 0.0f, 0.0f);
	}

	public static Offsets offsets(double ageSeconds, float horizontalSpeed, float turnRateDegPerSecond) {
		return offsets(ageSeconds, horizontalSpeed, 0.0f, turnRateDegPerSecond, false);
	}

	public static Offsets offsets(double ageSeconds, float horizontalSpeed, float verticalSpeed,
			float turnRateDegPerSecond, boolean gliding) {
		float idleWeight = 1.0f - clamp(horizontalSpeed / 0.12f, 0.0f, 1.0f);
		float speed = (float) Math.sqrt(horizontalSpeed * horizontalSpeed + verticalSpeed * verticalSpeed);
		float motionWeight = clamp((speed - 0.12f) / 0.35f, 0.0f, 1.0f);
		if (gliding) {
			motionWeight = Math.max(motionWeight, 0.65f);
		}

		double flutter = Math.sin(ageSeconds * 1.6) * 0.6
				+ Math.sin(ageSeconds * 2.7 + 1.3) * 0.4;
		double sway = Math.sin(ageSeconds * 0.9 + 0.4)
				+ 0.35 * Math.sin(ageSeconds * 1.7 + 2.1);

		double lateral = Math.sin(ageSeconds * 5.3 + 1.1) * 3.0
				+ Math.sin(ageSeconds * 9.7 + 0.3) * 1.2;
		double twist = Math.sin(ageSeconds * 4.1 + 0.7) * 3.5
				+ Math.sin(ageSeconds * 7.9 + 2.2) * 1.0;

		float flap = (float) (flutter * 4.5 * idleWeight)
				+ (float) (Math.sin(ageSeconds * 6.1 + 0.9) * 1.8 * motionWeight);
		float lean = (float) (sway * 2.5 * idleWeight) + (float) (lateral * motionWeight);
		float lean2 = clamp(-turnRateDegPerSecond * 0.02f, -8.0f, 8.0f)
				+ (float) (Math.sin(ageSeconds * 1.1) * 1.8 * idleWeight)
				+ (float) (twist * motionWeight);

		return new Offsets(
				clamp(flap, -MAX_OFFSET_DEGREES, MAX_OFFSET_DEGREES),
				clamp(lean, -MAX_OFFSET_DEGREES, MAX_OFFSET_DEGREES),
				clamp(lean2, -MAX_OFFSET_DEGREES, MAX_OFFSET_DEGREES));
	}

	private static float clamp(float value, float min, float max) {
		return Math.max(min, Math.min(max, value));
	}
}
