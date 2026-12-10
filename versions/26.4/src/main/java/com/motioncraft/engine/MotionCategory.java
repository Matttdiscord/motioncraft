package com.motioncraft.engine;

public enum MotionCategory {
	MOVEMENT("movement"),
	INTERACTION("interaction"),
	ENVIRONMENT("environment"),
	EQUIPMENT("equipment");
	private final String key;

	MotionCategory(String key) {
		this.key = key;
	}

	public String key() {
		return key;
	}
}
