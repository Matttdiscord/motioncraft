package com.motioncraft.client.motion;

import com.motioncraft.engine.Emote;

public final class EmoteRecorder {
	private Emote emote = Emote.NONE;
	private int remainingTicks;

	public void record(Emote emote, int ticks) {
		if (emote == null || emote == Emote.NONE || ticks <= 0) {
			return;
		}
		this.emote = emote;
		this.remainingTicks = ticks;
	}

	public void tick() {
		if (remainingTicks > 0) {
			--remainingTicks;
		}
		if (remainingTicks <= 0) {
			emote = Emote.NONE;
		}
	}

	public void cancel() {
		emote = Emote.NONE;
		remainingTicks = 0;
	}

	public Emote emote() {
		return emote;
	}
}
