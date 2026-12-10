package com.motioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.motioncraft.engine.Bone;
import com.motioncraft.engine.Pose;

public final class FirstPersonPose {
	private static final float MAX_DEGREES = 16.0f;
	private static final float BODY_FACTOR = 0.22f;
	private static final float HEAD_FACTOR = 0.16f;
	private static final float ARM_FACTOR = 0.18f;
	private static final float OFFSET_FACTOR = 0.04f;

	private FirstPersonPose() {
	}

	public static void apply(PoseStack poseStack, Pose pose) {
		if (pose.isZero()) {
			return;
		}

		float pitch = clamp(BODY_FACTOR * pose.pitch(Bone.BODY)
				+ HEAD_FACTOR * pose.pitch(Bone.HEAD)
				+ ARM_FACTOR * (pose.pitch(Bone.RIGHT_ARM) + pose.pitch(Bone.LEFT_ARM)) * 0.5f);
		float yaw = clamp(BODY_FACTOR * pose.yaw(Bone.BODY)
				+ HEAD_FACTOR * pose.yaw(Bone.HEAD)
				+ ARM_FACTOR * (pose.yaw(Bone.RIGHT_ARM) + pose.yaw(Bone.LEFT_ARM)) * 0.5f);
		float roll = clamp(BODY_FACTOR * pose.roll(Bone.BODY)
				+ HEAD_FACTOR * pose.roll(Bone.HEAD)
				+ ARM_FACTOR * (pose.roll(Bone.RIGHT_ARM) + pose.roll(Bone.LEFT_ARM)) * 0.5f);

		poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
		poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
		poseStack.mulPose(Axis.ZP.rotationDegrees(roll));

		poseStack.translate(
				pose.offsetX() * OFFSET_FACTOR,
				-pose.offsetY() * OFFSET_FACTOR,
				pose.offsetZ() * OFFSET_FACTOR * 0.5f);
	}

	private static float clamp(float degrees) {
		return Math.max(-MAX_DEGREES, Math.min(MAX_DEGREES, degrees));
	}
}
