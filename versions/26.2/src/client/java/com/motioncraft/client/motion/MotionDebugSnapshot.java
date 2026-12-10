package com.motioncraft.client.motion;

import com.motioncraft.engine.Emote;
import com.motioncraft.engine.Pose;

public record MotionDebugSnapshot(
		String locomotion,
		String oneShot,
		boolean emotePlaying,
		String action,
		float actionWeight,
		String equipment,
		float equipmentWeight,
		String ambient,
		float ambientWeight,
		String inspect,
		float inspectWeight,
		String status,
		float statusWeight,
		String reaction,
		float reactionWeight,
		Emote emote,
		Pose pose) {
}
