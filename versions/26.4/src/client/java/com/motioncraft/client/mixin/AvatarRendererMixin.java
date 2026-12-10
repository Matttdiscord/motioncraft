package com.motioncraft.client.mixin;

import com.motioncraft.client.MotionCraftClient;
import com.motioncraft.engine.CapeMotion;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;"
					+ "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
			at = @At("TAIL"))
	private void motioncraft$animateCape(Avatar entity, AvatarRenderState state, float partialTick,
			CallbackInfo info) {
		MotionCraftClient client = MotionCraftClient.get();
		if (client == null || !client.capeEnabled()) {
			return;
		}

		double ageSeconds = state.ageInTicks / 20.0;
		Vec3 movement = entity.getDeltaMovement();
		float horizontalSpeed = (float) Math.sqrt(movement.x * movement.x + movement.z * movement.z);
		float verticalSpeed = (float) movement.y;
		float turnRate = Mth.wrapDegrees(entity.yBodyRot - entity.yBodyRotO) * 20.0f;

		CapeMotion.Offsets offsets = CapeMotion.offsets(ageSeconds, horizontalSpeed, verticalSpeed,
				turnRate, entity.isFallFlying());
		state.capeFlap += offsets.flap();
		state.capeLean += offsets.lean();
		state.capeLean2 += offsets.lean2();
	}
}
