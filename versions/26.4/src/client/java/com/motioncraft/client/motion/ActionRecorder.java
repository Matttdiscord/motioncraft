package com.motioncraft.client.motion;

import com.motioncraft.engine.MotionAction;

public final class ActionRecorder {
	private MotionAction action = MotionAction.NONE;
	private int totalTicks;
	private int remainingTicks;

	public void record(MotionAction action, int ticks) {
		if (action == null || action == MotionAction.NONE || ticks <= 0) {
			return;
		}
		this.action = action;
		this.totalTicks = ticks;
		this.remainingTicks = ticks;
	}

	public void tick() {
		if (remainingTicks > 0) {
			remainingTicks--;
		}
		if (remainingTicks <= 0) {
			clear();
		}
	}

	public void clear() {
		action = MotionAction.NONE;
		totalTicks = 0;
		remainingTicks = 0;
	}

	public MotionAction action() {
		return action;
	}

	public int elapsedTicks() {
		return totalTicks - remainingTicks;
	}

	public float progress() {
		return totalTicks <= 0 ? 0.0f : (float) elapsedTicks() / totalTicks;
	}

	public boolean active() {
		return remainingTicks > 0;
	}
}
