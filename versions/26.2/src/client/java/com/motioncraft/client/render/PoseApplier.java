package com.motioncraft.client.render;

import com.motioncraft.engine.Bone;
import com.motioncraft.engine.Pose;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;

public final class PoseApplier {
	private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);

	private PoseApplier() {
	}

	public static void apply(PlayerModel model, Pose pose) {
		if (pose.isZero()) {
			return;
		}
		applyOffset(model.root(), pose);
		apply(model.head, pose, Bone.HEAD);
		apply(model.body, pose, Bone.BODY);
		apply(model.rightArm, pose, Bone.RIGHT_ARM);
		apply(model.leftArm, pose, Bone.LEFT_ARM);
		apply(model.rightLeg, pose, Bone.RIGHT_LEG);
		apply(model.leftLeg, pose, Bone.LEFT_LEG);
	}

	private static void applyOffset(ModelPart root, Pose pose) {
		root.x += pose.offsetX();
		root.y += pose.offsetY();
		root.z += pose.offsetZ();
	}

	private static void apply(ModelPart part, Pose pose, Bone bone) {
		part.xRot += pose.pitch(bone) * DEG_TO_RAD;
		part.yRot += pose.yaw(bone) * DEG_TO_RAD;
		part.zRot += pose.roll(bone) * DEG_TO_RAD;
	}
}
