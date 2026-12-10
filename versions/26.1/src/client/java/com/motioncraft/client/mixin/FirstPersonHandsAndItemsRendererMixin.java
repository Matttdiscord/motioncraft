package com.motioncraft.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.motioncraft.client.MotionCraftClient;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
	@Inject(method = "renderHandsWithItems", at = @At("HEAD"))
	private void motioncraft$applyFirstPersonPose(float partialTicks, PoseStack poseStack,
			SubmitNodeCollector submitNodeCollector, LocalPlayer player, int renderHands, CallbackInfo info) {
		if (player == null) {
			return;
		}
		MotionCraftClient.get().applyFirstPersonPose(poseStack, player.getId(),
				player.walkAnimation.position(partialTicks), player.walkAnimation.speed(partialTicks));
	}
}
