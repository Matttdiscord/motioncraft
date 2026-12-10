package com.motioncraft.engine;

import java.util.Locale;

public enum Emote {
	NONE,

	WAVE,

	CLAP,

	ANGRY,

	CELEBRATE;

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	public String translationKey() {
		return "motioncraft.emote." + key();
	}

	public static Emote byKey(String key) {
		if (key == null) {
			return NONE;
		}
		for (Emote emote : values()) {
			if (emote.key().equalsIgnoreCase(key)) {
				return emote;
			}
		}
		return NONE;
	}
}
