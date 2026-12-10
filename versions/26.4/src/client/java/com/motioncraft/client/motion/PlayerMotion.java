package com.motioncraft.client.motion;

import com.motioncraft.client.render.PoseApplier;
import com.motioncraft.engine.AnimationClip;
import com.motioncraft.engine.Emote;
import com.motioncraft.engine.MotionAction;
import com.motioncraft.engine.MotionClipRegistry;
import com.motioncraft.engine.MotionEngine;
import com.motioncraft.engine.MotionSettings;
import com.motioncraft.engine.MotionState;
import com.motioncraft.engine.Pose;
import com.motioncraft.engine.ToolKind;

import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class PlayerMotion {
	private static final double NANOS_PER_SECOND = 1_000_000_000.0;
	private static final double LOD_INTERVAL_SECONDS = 1.0 / 30.0;

	private final MotionEngine engine = new MotionEngine(MotionClipRegistry.shared().resolve());
	private final ActionRecorder recorder = new ActionRecorder();
	private final EmoteRecorder emoteRecorder = new EmoteRecorder();

	private boolean initialized;
	private long lastUpdateNanos;
	private int lastTick = Integer.MIN_VALUE;
	private int lastYawTick = Integer.MIN_VALUE;
	private float lastTickYaw;
	private float tickTurnRate;
	private int lastHurtTime;
	private boolean hurtCaptured;
	private float hurtSide;
	private float hurtForward;
	private float hurtImpact;
	private int lastEnvironmentTick = Integer.MIN_VALUE;
	private boolean environmentRaining;
	private boolean environmentHot;
	private boolean environmentHungry;
	private int environmentFoodLevel = 20;
	private boolean environmentNauseous;
	private boolean environmentPoisoned;
	private boolean environmentWeak;
	private Pose pose = Pose.ZERO;

	public boolean playClip(String id, MotionSettings settings) {
		return engine.playOnce(id, settings);
	}

	public void reloadClips(Map<String, AnimationClip> clips) {
		engine.reload(clips);
	}

	public void updateAndApply(Player player, PlayerModel model, MotionSettings settings, boolean lod,
			float walkPhase, float gaitAmount) {
		update(player, settings, lod, walkPhase, gaitAmount);
		PoseApplier.apply(model, pose);
	}

	public void update(Player player, MotionSettings settings, boolean lod, float walkPhase, float gaitAmount) {
		long now = System.nanoTime();
		double delta = initialized ? (now - lastUpdateNanos) / NANOS_PER_SECOND : 1.0 / 60.0;

		boolean due;
		if (!settings.frameByFrame()) {
			due = player.tickCount != lastTick;
		} else if (lod && initialized) {
			due = (now - lastUpdateNanos) >= (long) (LOD_INTERVAL_SECONDS * NANOS_PER_SECOND);
		} else {
			due = true;
		}

		if (due) {
			recorder.tick();
			emoteRecorder.tick();
			MotionState state = sample(player, walkPhase, gaitAmount);
			engine.update(state, settings, delta);
			pose = engine.pose();

			initialized = true;
			lastUpdateNanos = now;
			lastTick = player.tickCount;
		}
	}

	public void recordAction(MotionAction action, int ticks) {
		recorder.record(action, ticks);
	}

	public void recordEmote(Emote emote, int ticks) {
		emoteRecorder.record(emote, ticks);
	}

	public boolean emotePlaying() {
		return engine.emotePlaying();
	}

	public boolean cancelEmote() {
		emoteRecorder.cancel();
		return engine.cancelEmote();
	}

	public void applyCached(PlayerModel model) {
		PoseApplier.apply(model, pose);
	}

	public Pose pose() {
		return pose;
	}

	public MotionDebugSnapshot snapshot() {
		return new MotionDebugSnapshot(
				engine.currentClipId(),
				engine.oneShotClipId(),
				engine.emotePlaying(),
				engine.actionClipId(),
				engine.actionWeight(),
				engine.equipmentClipId(),
				engine.equipmentWeight(),
				engine.ambientClipId(),
				engine.ambientWeight(),
				engine.inspectClipId(),
				engine.inspectWeight(),
				engine.statusClipId(),
				engine.statusWeight(),
				engine.reactionClipId(),
				engine.reactionWeight(),
				emoteRecorder.emote(),
				pose);
	}

	private MotionState sample(Player player, float walkPhase, float gaitAmount) {
		Vec3 movement = player.getDeltaMovement();
		float horizontalSpeed = (float) Math.sqrt(movement.x * movement.x + movement.z * movement.z);
		float verticalVelocity = (float) movement.y;

		if (player.tickCount != lastYawTick) {
			float yaw = player.getYRot();
			if (lastYawTick != Integer.MIN_VALUE) {
				int ticks = Math.max(1, player.tickCount - lastYawTick);
				tickTurnRate = (float) (Mth.wrapDegrees(yaw - lastTickYaw) * 20.0 / ticks);
			}
			lastTickYaw = yaw;
			lastYawTick = player.tickCount;
		}
		float turnRate = tickTurnRate;

		float healthRatio = player.getMaxHealth() > 0.0f
				? player.getHealth() / player.getMaxHealth()
				: 1.0f;

		boolean climbing = player.onClimbable()
				&& (!player.onGround() || Math.abs(movement.y) > 0.01);

		boolean crawling = !player.isInWater() && player.isVisuallySwimming();

		ActionInfo action = resolveAction(player);
		ToolKind tool = ToolResolver.resolve(player.getMainHandItem());
		if (tool == ToolKind.NONE) {
			tool = ToolResolver.resolve(player.getOffhandItem());
		}

		int maxAir = Math.max(1, player.getMaxAirSupply());

		HurtInfo hurt = sampleHurt(player);
		boolean leftHanded = player.getMainArm() == HumanoidArm.LEFT;
		updateEnvironment(player);

		return MotionState.builder()
				.onGround(player.onGround())
				.inWater(player.isInWater())
				.underWater(player.isUnderWater())
				.swimming(player.isSwimming())
				.sprinting(player.isSprinting())
				.sneaking(player.isShiftKeyDown())
				.riding(player.isPassenger())
				.usingItem(player.isUsingItem())
				.mining(action.action() == MotionAction.MINE)
				.horizontalSpeed(horizontalSpeed)
				.verticalVelocity(verticalVelocity)
				.turnRate(turnRate)
				.healthRatio(healthRatio)
				.airTicks(player.getAirSupply())
				.fallDistance((float) player.fallDistance)
				.walkPhase(walkPhase)
				.gliding(player.isFallFlying())
				.gaitAmount(gaitAmount)
				.climbing(climbing)
				.crawling(crawling)
				.action(action.action())
				.actionProgress(action.progress())
				.actionTicks(action.ticks())
				.swingProgress(Math.clamp(player.getSwingAnimation(0.0f), 0.0f, 1.0f))
				.tool(tool)
				.onFire(player.isOnFire())
				.frozen(player.isFullyFrozen())
				.wet(player.isInWaterOrRain())
				.lowAir(player.getAirSupply() < maxAir / 4)
				.sleeping(player.isSleeping())
				.night(player.level().getSkyDarken() > 4)
				.hurtAmount(hurt.amount())
				.hurtSide(hurt.side())
				.hurtForward(hurt.forward())
				.hurtImpact(hurt.impact())
				.leftHanded(leftHanded)
				.raining(environmentRaining)
				.hot(environmentHot)
				.hungry(environmentHungry)
				.foodLevel(environmentFoodLevel)
				.nauseous(environmentNauseous)
				.poisoned(environmentPoisoned)
				.weak(environmentWeak)
				.emote(emoteRecorder.emote())
				.build();
	}

	private void updateEnvironment(Player player) {
		if (player.tickCount == lastEnvironmentTick) {
			return;
		}
		lastEnvironmentTick = player.tickCount;
		environmentRaining = player.level().isRainingAt(player.blockPosition());
		environmentHot = player.level().dimension() == Level.NETHER
				|| player.level().getBiome(player.blockPosition()).value().getBaseTemperature() > 0.95f;
		environmentFoodLevel = player.getFoodData().getFoodLevel();

		environmentHungry = environmentFoodLevel < 6;
		environmentNauseous = player.hasEffect(MobEffects.NAUSEA);
		environmentPoisoned = player.hasEffect(MobEffects.POISON);
		environmentWeak = player.hasEffect(MobEffects.WEAKNESS);
	}

	private HurtInfo sampleHurt(Player player) {
		int hurtTime = player.hurtTime;
		if (hurtTime <= 0) {
			lastHurtTime = 0;
			hurtCaptured = false;
			return HurtInfo.NONE;
		}
		if (hurtTime > lastHurtTime) {
			hurtCaptured = false;
			hurtSide = 0.0f;
			hurtForward = 0.0f;
			hurtImpact = 0.2f;
		}
		lastHurtTime = hurtTime;

		if (!hurtCaptured) {
			Vec3 velocity = player.getDeltaMovement();
			double speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
			if (speed > 0.05) {
				double yaw = Math.toRadians(player.getYRot());
				double forwardX = -Math.sin(yaw);
				double forwardZ = Math.cos(yaw);
				double leftX = Math.cos(yaw);
				double leftZ = Math.sin(yaw);
				hurtForward = Math.clamp(
						(float) ((velocity.x * forwardX + velocity.z * forwardZ) / speed), -1.0f, 1.0f);
				hurtSide = Math.clamp(
						(float) ((velocity.x * leftX + velocity.z * leftZ) / speed), -1.0f, 1.0f);
				double total = speed + Math.max(0.0, velocity.y);
				hurtImpact = Math.clamp((float) total, 0.0f, 1.0f);
				hurtCaptured = true;
			}
		}

		float amount = hurtTime / (float) Math.max(1, player.hurtDuration);
		return new HurtInfo(Math.clamp(amount, 0.0f, 1.0f), hurtSide, hurtForward, hurtImpact);
	}

	private ActionInfo resolveAction(Player player) {
		if (player.isAutoSpinAttack()) {
			return new ActionInfo(MotionAction.TRIDENT_SPIN, 1.0f, player.getTicksUsingItem());
		}

		if (player.isUsingItem()) {
			ItemStack stack = player.getUseItem();
			MotionAction use = fromUseAnimation(stack.getUseAnimation());
			if (use != MotionAction.NONE) {
				int ticks = player.getTicksUsingItem();
				int duration = Math.max(1, stack.getUseDuration(player));
				float progress = Math.clamp((float) ticks / duration, 0.0f, 1.0f);
				return new ActionInfo(use, progress, ticks);
			}
		}

		if (player.isBlocking()) {
			return new ActionInfo(MotionAction.BLOCK, 1.0f, player.getTicksUsingItem());
		}

		if (isLocalMining(player)) {
			return new ActionInfo(MotionAction.MINE, 1.0f, 0);
		}

		if (recorder.active()) {
			return new ActionInfo(recorder.action(), recorder.progress(), recorder.elapsedTicks());
		}

		if (player.isSwinging() || player.getSwingAnimation(0.0f) > 0.0f) {
			boolean local = Minecraft.getInstance().player == player;
			return new ActionInfo(local ? MotionAction.ATTACK : classifyRemoteSwing(player), 0.0f, 0);
		}

		return ActionInfo.NONE;
	}

	private static MotionAction classifyRemoteSwing(Player player) {
		ToolKind held = ToolResolver.resolve(player.getMainHandItem());
		if (held == ToolKind.MACE) {
			return MotionAction.MACE_SMASH;
		}
		if (held == ToolKind.SPEAR) {
			return MotionAction.SPEAR_THRUST;
		}
		Vec3 velocity = player.getDeltaMovement();
		if (!player.onGround() && !player.isInWater() && velocity.y < -0.05
				&& player.fallDistance > 0.0f) {
			return MotionAction.ATTACK_CRIT;
		}
		double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
		if (held == ToolKind.SWORD && player.onGround() && !player.isSprinting() && horizontal > 0.05) {
			return MotionAction.ATTACK_SWEEP;
		}
		return MotionAction.ATTACK;
	}

	private static MotionAction fromUseAnimation(ItemUseAnimation animation) {
		return switch (animation) {
			case EAT -> MotionAction.EAT;
			case DRINK -> MotionAction.DRINK;
			case BLOCK -> MotionAction.BLOCK;
			case BOW -> MotionAction.BOW;
			case CROSSBOW -> MotionAction.CROSSBOW_CHARGE;
			case TRIDENT -> MotionAction.TRIDENT_CHARGE;
			case SPYGLASS -> MotionAction.SPYGLASS;
			case TOOT_HORN -> MotionAction.TOOT_HORN;
			case BRUSH -> MotionAction.BRUSH;
			case BUNDLE -> MotionAction.BUNDLE;
			case SPEAR -> MotionAction.SPEAR;
			default -> MotionAction.NONE;
		};
	}

	private static boolean isLocalMining(Player player) {
		Minecraft client = Minecraft.getInstance();
		return client.player == player && client.gameMode != null && client.gameMode.isDestroying();
	}

	private record ActionInfo(MotionAction action, float progress, int ticks) {
		private static final ActionInfo NONE = new ActionInfo(MotionAction.NONE, 0.0f, 0);
	}

	private record HurtInfo(float amount, float side, float forward, float impact) {
		private static final HurtInfo NONE = new HurtInfo(0.0f, 0.0f, 0.0f, 0.0f);
	}
}
