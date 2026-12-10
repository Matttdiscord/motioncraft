package com.motioncraft.client.mixin;

import com.motioncraft.client.MotionCraftClient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	@Inject(
			method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
			at = @At("TAIL"))
	private void motioncraft$applyPose(AvatarRenderState state, CallbackInfo info) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) {
			return;
		}

		Entity entity = client.level.getEntity(state.id);
		if (entity instanceof Player player) {
			MotionCraftClient.get().applyPose(player, (PlayerModel) (Object) this,
					state.walkAnimationPos, state.walkAnimationSpeed);
		}
	}
}
