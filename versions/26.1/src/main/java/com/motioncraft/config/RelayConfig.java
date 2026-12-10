package com.motioncraft.config;

public final class RelayConfig {
	public static final int CURRENT_SCHEMA = 1;

	public int schemaVersion = CURRENT_SCHEMA;
	public boolean enabled = true;
	public double radius = 64.0;
	public int maxEmotes = 6;
	public double windowSeconds = 2.0;

	public static RelayConfig defaults() {
		return new RelayConfig();
	}

	public void normalize() {
		schemaVersion = CURRENT_SCHEMA;
		radius = clamp(radius, 8.0, 512.0);
		maxEmotes = Math.max(1, Math.min(64, maxEmotes));
		windowSeconds = clamp(windowSeconds, 0.5, 60.0);
	}

	private static double clamp(double value, double min, double max) {
		if (!Double.isFinite(value)) {
			return min;
		}
		return Math.max(min, Math.min(max, value));
	}
}
