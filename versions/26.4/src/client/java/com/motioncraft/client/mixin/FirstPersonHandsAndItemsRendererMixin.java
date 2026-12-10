package com.motioncraft.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.motioncraft.client.MotionCraftClient;

import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
	@Inject(
			method = "submitHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;"
					+ "Lnet/minecraft/client/renderer/SubmitNodeCollector;"
					+ "Lnet/minecraft/client/renderer/state/level/PlayerRenderState;"
					+ "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;)V",
			at = @At("HEAD"))
	private void motioncraft$applyFirstPersonPose(float partialTicks, PoseStack poseStack,
			SubmitNodeCollector submitNodeCollector, PlayerRenderState playerState,
			FirstPersonHandsAndItemsRenderState state, CallbackInfo info) {
		AvatarRenderState avatar = playerState.avatarRenderState;
		if (avatar == null) {
			return;
		}
		MotionCraftClient.get().applyFirstPersonPose(poseStack, avatar.id,
				avatar.walkAnimationPos, avatar.walkAnimationSpeed);
	}
}
