package com.motioncraft.engine;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleFunction;

public final class MotionClips {
	public static final String IDLE = "idle";
	public static final String WALK = "walk";
	public static final String RUN = "run";
	public static final String SNEAK = "sneak";
	public static final String SNEAK_IDLE = "sneak_idle";
	public static final String SNEAK_WALK = "sneak_walk";
	public static final String FLOAT = "float";
	public static final String SWIM_SURFACE = "swim_surface";
	public static final String SWIM_UNDER = "swim_under";
	public static final String SWIM = "swim";
	public static final String FALL = "fall";
	public static final String JUMP = "jump";
	public static final String LAND = "land";
	public static final String CLIMB = "climb";
	public static final String CRAWL = "crawl";
	public static final String ELYTRA = "elytra";
	public static final String ELYTRA_LAND = "elytra_land";
	public static final String BRAKE = "brake";
	public static final String TURN = "turn";
	public static final String CAPE = "cape";

	public static final String ATTACK = "attack";
	public static final String ATTACK_CRIT = "attack_crit";
	public static final String ATTACK_SWEEP = "attack_sweep";
	public static final String MINE = "mine";
	public static final String PLACE = "place";
	public static final String INTERACT = "interact";
	public static final String CONTAINER_OPEN = "container_open";
	public static final String EAT = "eat";
	public static final String DRINK = "drink";
	public static final String BLOCK = "block";
	public static final String BOW = "bow";
	public static final String BOW_DRAW = "bow_draw";
	public static final String BOW_SHOOT = "bow_shoot";
	public static final String CROSSBOW_CHARGE = "crossbow_charge";
	public static final String CROSSBOW_SHOOT = "crossbow_shoot";
	public static final String TRIDENT_CHARGE = "trident_charge";
	public static final String TRIDENT_THROW = "trident_throw";
	public static final String TRIDENT_SPIN = "trident_spin";
	public static final String SPYGLASS = "spyglass";
	public static final String TOOT_HORN = "toot_horn";
	public static final String BRUSH = "brush";
	public static final String FISHING_CAST = "fishing_cast";
	public static final String FISHING_REEL = "fishing_reel";
	public static final String BUCKET = "bucket";
	public static final String THROW = "throw";
	public static final String FIREWORK = "firework";
	public static final String LEASH = "leash";
	public static final String BUNDLE = "bundle";
	public static final String SPEAR = "spear";
	public static final String SPEAR_THRUST = "spear_thrust";
	public static final String MACE_SMASH = "mace_smash";
	public static final String MACE_LAND = "mace_land";

	public static final String HURT_FRONT = "hurt_front";
	public static final String HURT_BACK = "hurt_back";
	public static final String HURT_SIDE = "hurt_side";
	public static final String SHIELD_HIT = "shield_hit";
	public static final String EXPLOSION_GUARD = "explosion_guard";

	public static final String EMOTE_WAVE = "emote_wave";
	public static final String EMOTE_CLAP = "emote_clap";
	public static final String EMOTE_ANGRY = "emote_angry";
	public static final String EMOTE_CELEBRATE = "emote_celebrate";

	public static final String TOOL_SWORD = "tool_sword";
	public static final String TOOL_AXE = "tool_axe";
	public static final String TOOL_PICKAXE = "tool_pickaxe";
	public static final String TOOL_SHOVEL = "tool_shovel";
	public static final String TOOL_HOE = "tool_hoe";
	public static final String TOOL_MACE = "tool_mace";
	public static final String MACE_READY = "mace_ready";
	public static final String TOOL_BOW = "tool_bow";
	public static final String TOOL_CROSSBOW = "tool_crossbow";
	public static final String TOOL_TRIDENT = "tool_trident";
	public static final String TOOL_SPEAR = "tool_spear";
	public static final String TOOL_SHIELD = "tool_shield";
	public static final String TOOL_SPYGLASS = "tool_spyglass";
	public static final String TOOL_BRUSH = "tool_brush";
	public static final String TOOL_FISHING_ROD = "tool_fishing_rod";
	public static final String TOOL_HORN = "tool_horn";
	public static final String TOOL_TORCH = "tool_torch";
	public static final String TOOL_MAP = "tool_map";
	public static final String TOOL_COMPASS = "tool_compass";
	public static final String TOOL_CLOCK = "tool_clock";
	public static final String TOOL_SHEARS = "tool_shears";
	public static final String TOOL_FLINT_AND_STEEL = "tool_flint_and_steel";

	public static final String INSPECT_SWORD = "inspect_sword";
	public static final String INSPECT_PICKAXE = "inspect_pickaxe";
	public static final String INSPECT_SPEAR = "inspect_spear";
	public static final String INSPECT_MACE = "inspect_mace";

	public static final String AMBIENT_LOOK = "ambient_look";
	public static final String AMBIENT_STRETCH = "ambient_stretch";
	public static final String AMBIENT_YAWN = "ambient_yawn";
	public static final String AMBIENT_WEIGHT_SHIFT = "ambient_weight_shift";
	public static final String AMBIENT_CHECK_HANDS = "ambient_check_hands";
	public static final String AMBIENT_TAP_FOOT = "ambient_tap_foot";
	public static final String AMBIENT_ROLL_SHOULDERS = "ambient_roll_shoulders";
	public static final String AMBIENT_CRACK_NECK = "ambient_crack_neck";
	public static final String AMBIENT_SIGH = "ambient_sigh";
	public static final String AMBIENT_LOOK_MOON = "ambient_look_moon";
	public static final String AMBIENT_SHIVER = "ambient_shiver";
	public static final String AMBIENT_WET_SHAKE = "ambient_wet_shake";
	public static final String AMBIENT_PANIC_FIRE = "ambient_panic_fire";
	public static final String AMBIENT_GASP = "ambient_gasp";
	public static final String AMBIENT_SLEEP = "ambient_sleep";
	public static final String AMBIENT_RAIN = "ambient_rain";
	public static final String AMBIENT_HEAT = "ambient_heat";
	public static final String AMBIENT_LOW_HEALTH = "ambient_low_health";
	public static final String AMBIENT_HUNGRY = "ambient_hungry";

	public static final String HUNGER_PANG = "hunger_pang";
	public static final String STATUS_NAUSEA = "status_nausea";
	public static final String STATUS_POISON = "status_poison";
	public static final String STATUS_WEAK = "status_weak";

	private static final double TWO_PI = Math.PI * 2.0;
	private static final Map<String, AnimationClip> DEFAULTS = buildDefaults();
	private static final Set<String> CONFIG_IDS = buildConfigIds();

	private MotionClips() {
	}

	public static Map<String, AnimationClip> defaults() {
		return DEFAULTS;
	}

	public static Set<String> ids() {
		return DEFAULTS.keySet();
	}

	public static Set<String> configIds() {
		return CONFIG_IDS;
	}

	public static Set<String> configIds(MotionCategory category) {
		Set<String> result = new LinkedHashSet<>();
		for (AnimationClip clip : DEFAULTS.values()) {
			if (clip.category() == category) {
				result.add(clip.configId());
			}
		}
		if (category == MotionCategory.MOVEMENT) {
			result.add(TURN);
			result.add(CAPE);
		}
		return Collections.unmodifiableSet(result);
	}

	private static Set<String> buildConfigIds() {
		Set<String> ids = new LinkedHashSet<>();
		for (AnimationClip clip : DEFAULTS.values()) {
			ids.add(clip.configId());
		}
		ids.add(TURN);
		ids.add(CAPE);
		return Collections.unmodifiableSet(ids);
	}

	private static Map<String, AnimationClip> buildDefaults() {
		Map<String, AnimationClip> clips = new LinkedHashMap<>();

		clips.put(IDLE, idle());
		clips.put(WALK, walk());
		clips.put(RUN, run());
		clips.put(SNEAK_IDLE, sneakIdle());
		clips.put(SNEAK_WALK, sneakWalk());
		clips.put(FLOAT, floatIdle());
		clips.put(SWIM_SURFACE, swimSurface());
		clips.put(SWIM_UNDER, swimUnder());
		clips.put(CLIMB, climb());
		clips.put(CRAWL, crawl());
		clips.put(ELYTRA, elytra());
		clips.put(ELYTRA_LAND, elytraLand());
		clips.put(FALL, fall());
		clips.put(JUMP, jump());
		clips.put(LAND, land());
		clips.put(BRAKE, brake());

		clips.put(ATTACK, attack());
		clips.put(ATTACK_CRIT, attackCrit());
		clips.put(ATTACK_SWEEP, attackSweep());
		clips.put(MINE, mine());
		clips.put(PLACE, place());
		clips.put(INTERACT, interact());
		clips.put(CONTAINER_OPEN, containerOpen());
		clips.put(EAT, eat());
		clips.put(DRINK, drink());
		clips.put(BLOCK, block());
		clips.put(BOW, bow());
		clips.put(BOW_DRAW, bowDraw());
		clips.put(BOW_SHOOT, bowShoot());
		clips.put(CROSSBOW_CHARGE, crossbowCharge());
		clips.put(CROSSBOW_SHOOT, crossbowShoot());
		clips.put(TRIDENT_CHARGE, tridentCharge());
		clips.put(TRIDENT_THROW, tridentThrow());
		clips.put(TRIDENT_SPIN, tridentSpin());
		clips.put(SPYGLASS, spyglass());
		clips.put(TOOT_HORN, tootHorn());
		clips.put(BRUSH, brush());
		clips.put(FISHING_CAST, fishingCast());
		clips.put(FISHING_REEL, fishingReel());
		clips.put(BUCKET, bucket());
		clips.put(THROW, throwItem());
		clips.put(FIREWORK, firework());
		clips.put(LEASH, leash());
		clips.put(BUNDLE, bundle());
		clips.put(SPEAR, spear());
		clips.put(SPEAR_THRUST, spearThrust());
		clips.put(MACE_SMASH, maceSmash());
		clips.put(MACE_LAND, maceLand());

		clips.put(HURT_FRONT, hurtFront());
		clips.put(HURT_BACK, hurtBack());
		clips.put(HURT_SIDE, hurtSide());
		clips.put(SHIELD_HIT, shieldHit());
		clips.put(EXPLOSION_GUARD, explosionGuard());

		clips.put(EMOTE_WAVE, emoteWave());
		clips.put(EMOTE_CLAP, emoteClap());
		clips.put(EMOTE_ANGRY, emoteAngry());
		clips.put(EMOTE_CELEBRATE, emoteCelebrate());

		clips.put(TOOL_SWORD, toolSword());
		clips.put(TOOL_AXE, toolAxe());
		clips.put(TOOL_PICKAXE, toolPickaxe());
		clips.put(TOOL_SHOVEL, toolShovel());
		clips.put(TOOL_HOE, toolHoe());
		clips.put(TOOL_MACE, toolMace());
		clips.put(MACE_READY, maceReady());
		clips.put(TOOL_BOW, toolBow());
		clips.put(TOOL_CROSSBOW, toolCrossbow());
		clips.put(TOOL_TRIDENT, toolTrident());
		clips.put(TOOL_SPEAR, toolSpear());
		clips.put(TOOL_SHIELD, toolShield());
		clips.put(TOOL_SPYGLASS, toolSpyglass());
		clips.put(TOOL_BRUSH, toolBrush());
		clips.put(TOOL_FISHING_ROD, toolFishingRod());
		clips.put(TOOL_HORN, toolHorn());
		clips.put(TOOL_TORCH, toolTorch());
		clips.put(TOOL_MAP, toolMap());
		clips.put(TOOL_COMPASS, toolCompass());
		clips.put(TOOL_CLOCK, toolClock());
		clips.put(TOOL_SHEARS, toolShears());
		clips.put(TOOL_FLINT_AND_STEEL, toolFlintAndSteel());

		clips.put(INSPECT_SWORD, inspectSword());
		clips.put(INSPECT_PICKAXE, inspectPickaxe());
		clips.put(INSPECT_SPEAR, inspectSpear());
		clips.put(INSPECT_MACE, inspectMace());

		clips.put(AMBIENT_LOOK, ambientLook());
		clips.put(AMBIENT_STRETCH, ambientStretch());
		clips.put(AMBIENT_YAWN, ambientYawn());
		clips.put(AMBIENT_WEIGHT_SHIFT, ambientWeightShift());
		clips.put(AMBIENT_CHECK_HANDS, ambientCheckHands());
		clips.put(AMBIENT_TAP_FOOT, ambientTapFoot());
		clips.put(AMBIENT_ROLL_SHOULDERS, ambientRollShoulders());
		clips.put(AMBIENT_CRACK_NECK, ambientCrackNeck());
		clips.put(AMBIENT_SIGH, ambientSigh());
		clips.put(AMBIENT_LOOK_MOON, ambientLookMoon());
		clips.put(AMBIENT_SHIVER, ambientShiver());
		clips.put(AMBIENT_WET_SHAKE, ambientWetShake());
		clips.put(AMBIENT_PANIC_FIRE, ambientPanicFire());
		clips.put(AMBIENT_GASP, ambientGasp());
		clips.put(AMBIENT_SLEEP, ambientSleep());
		clips.put(AMBIENT_RAIN, ambientRain());
		clips.put(AMBIENT_HEAT, ambientHeat());
		clips.put(AMBIENT_LOW_HEALTH, ambientLowHealth());
		clips.put(AMBIENT_HUNGRY, ambientHungry());
		clips.put(HUNGER_PANG, hungerPang());
		clips.put(STATUS_NAUSEA, statusNausea());
		clips.put(STATUS_POISON, statusPoison());
		clips.put(STATUS_WEAK, statusWeak());

		return Collections.unmodifiableMap(clips);
	}

	private static AnimationClip cycle(String id, String configId, MotionCategory category, float duration,
			int samples, boolean phaseLocked, DoubleFunction<Pose> poseAt) {
		AnimationClip.Builder builder = AnimationClip.builder(id, category, duration, true)
				.configId(configId)
				.phaseLocked(phaseLocked);
		for (int i = 0; i < samples; i++) {
			double unit = (double) i / samples;
			builder.keyframe((float) (unit * duration), poseAt.apply(unit * TWO_PI), Easing.LINEAR);
		}
		builder.keyframe(duration, poseAt.apply(0.0), Easing.LINEAR);
		return builder.build();
	}

	private static AnimationClip movementCycle(String id, String configId, float duration, int samples,
			boolean phaseLocked, DoubleFunction<Pose> poseAt) {
		return cycle(id, configId, MotionCategory.MOVEMENT, duration, samples, phaseLocked, poseAt);
	}

	private static AnimationClip hold(String id, float duration, DoubleFunction<Pose> poseAt) {
		return cycle(id, id, MotionCategory.INTERACTION, duration, 10, false, poseAt);
	}

	private static AnimationClip stance(String id, DoubleFunction<Pose> poseAt) {
		return cycle(id, id, MotionCategory.EQUIPMENT, 3.0f, 8, false, poseAt);
	}

	private static AnimationClip ambient(String id, float duration, DoubleFunction<Pose> poseAt) {
		return cycle(id, id, MotionCategory.ENVIRONMENT, duration, 8, false, poseAt);
	}

	private static AnimationClip status(String id, float duration, DoubleFunction<Pose> poseAt) {
		return cycle(id, id, MotionCategory.ENVIRONMENT, duration, 16, false, poseAt);
	}

	private static AnimationClip oneShot(String id, float duration, Pose start, Pose middle, Pose end) {
		return AnimationClip.builder(id, MotionCategory.INTERACTION, duration, false)
				.keyframe(0.0f, start, Easing.SINE_IN_OUT)
				.keyframe(duration * 0.38f, middle, Easing.SINE_IN_OUT)
				.keyframe(duration, end, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip idle() {
		return movementCycle(IDLE, IDLE, 20.0f, 64, false, phase -> {
			double breath = Math.sin(phase * 2.0);
			double weight = Math.sin(phase);
			double sway = Math.sin(phase + 0.4);

			double look = 0.45 * Math.sin(phase + 0.7)
					+ 0.25 * Math.sin(phase * 2.0 + 1.9)
					+ 0.15 * Math.sin(phase * 3.0 + 0.3);
			double glance = Math.pow(Math.max(0.0, Math.sin(phase * 2.0 + 0.9)), 3.0);
			double lookPitch = 0.55 * Math.sin(phase + 2.2) + 0.35 * Math.sin(phase * 3.0);
			double armSway = Math.sin(phase + 0.4) + 0.3 * Math.sin(phase * 2.0 + 1.1);
			return Pose.builder()
					.pitch(Bone.BODY, 0.6f + 0.5f * (float) breath)
					.roll(Bone.BODY, 2.4f * (float) weight)
					.yaw(Bone.BODY, 1.6f * (float) sway + 1.2f * (float) glance)
					.pitch(Bone.HEAD, -0.8f - 0.6f * (float) breath + 2.0f * (float) lookPitch)
					.yaw(Bone.HEAD, 12.0f * (float) look + 5.0f * (float) glance)
					.roll(Bone.HEAD, -1.2f * (float) weight + 2.0f * (float) glance)
					.pitch(Bone.RIGHT_ARM, -2.0f + 1.2f * (float) breath + 1.5f * (float) armSway)
					.pitch(Bone.LEFT_ARM, -2.0f + 1.2f * (float) breath - 1.5f * (float) armSway)
					.roll(Bone.RIGHT_ARM, 4.0f + 1.5f * (float) weight + 1.0f * (float) glance)
					.roll(Bone.LEFT_ARM, -4.0f + 1.5f * (float) weight + 1.0f * (float) glance)

					.offset(0.08f * (float) weight, -0.10f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip walk() {
		return movementCycle(WALK, WALK, 1.0f, 32, true, phase -> {
			double swing = Math.cos(phase);
			double sway = Math.sin(phase);
			double bob = Math.cos(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.BODY, -4.5f * (float) swing)
					.roll(Bone.BODY, 1.8f * (float) sway)
					.pitch(Bone.BODY, 0.8f + 0.4f * (float) bob)
					.yaw(Bone.HEAD, 3.6f * (float) swing)
					.roll(Bone.HEAD, -0.8f * (float) sway)
					.pitch(Bone.HEAD, -0.8f - 0.3f * (float) bob)
					.pitch(Bone.RIGHT_ARM, -1.5f)
					.pitch(Bone.LEFT_ARM, -1.5f)
					.roll(Bone.RIGHT_ARM, 1.5f)
					.roll(Bone.LEFT_ARM, -1.5f)

					.offset(0.0f, 0.14f * (float) Math.abs(sway), 0.0f)
					.build();
		});
	}

	private static AnimationClip run() {
		return movementCycle(RUN, RUN, 0.65f, 32, true, phase -> {
			double swing = Math.cos(phase);
			double sway = Math.sin(phase);
			double bob = Math.cos(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.BODY, -6.5f * (float) swing)
					.roll(Bone.BODY, 2.6f * (float) sway)
					.pitch(Bone.BODY, 1.6f + 0.5f * (float) bob)
					.yaw(Bone.HEAD, 5.0f * (float) swing)
					.roll(Bone.HEAD, -1.1f * (float) sway)
					.pitch(Bone.HEAD, -1.4f - 0.4f * (float) bob)
					.pitch(Bone.RIGHT_ARM, -2.0f)
					.pitch(Bone.LEFT_ARM, -2.0f)
					.roll(Bone.RIGHT_ARM, 2.0f)
					.roll(Bone.LEFT_ARM, -2.0f)

					.offset(0.0f, 0.22f * (float) Math.abs(sway), 0.0f)
					.build();
		});
	}

	private static AnimationClip sneakIdle() {
		return movementCycle(SNEAK_IDLE, SNEAK, 5.0f, 28, false, phase -> {
			double breath = Math.sin(phase * 2.0);
			double sway = Math.sin(phase);
			return Pose.builder()
					.roll(Bone.BODY, 1.0f * (float) sway)
					.yaw(Bone.BODY, 0.8f * (float) Math.sin(phase + 0.5))
					.pitch(Bone.HEAD, -0.5f - 0.5f * (float) breath)
					.yaw(Bone.HEAD, 4.0f * (float) Math.sin(phase + 1.0))
					.roll(Bone.HEAD, -0.5f * (float) sway)
					.pitch(Bone.RIGHT_ARM, -1.5f + 1.2f * (float) breath)
					.pitch(Bone.LEFT_ARM, -1.5f + 1.2f * (float) breath)
					.roll(Bone.RIGHT_ARM, 2.0f)
					.roll(Bone.LEFT_ARM, -2.0f)
					.offset(0.0f, -0.06f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip sneakWalk() {
		return movementCycle(SNEAK_WALK, SNEAK, 1.4f, 28, true, phase -> {
			double swing = Math.cos(phase);
			double sway = Math.sin(phase);
			double bob = Math.cos(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.BODY, -3.0f * (float) swing)
					.roll(Bone.BODY, 1.0f * (float) sway)
					.pitch(Bone.HEAD, -0.4f - 0.2f * (float) bob)
					.yaw(Bone.HEAD, 2.4f * (float) swing)
					.roll(Bone.HEAD, -0.4f * (float) sway)
					.pitch(Bone.RIGHT_ARM, -1.0f)
					.pitch(Bone.LEFT_ARM, -1.0f)
					.roll(Bone.RIGHT_ARM, 1.5f)
					.roll(Bone.LEFT_ARM, -1.5f)
					.offset(0.0f, 0.09f * (float) Math.abs(sway), 0.0f)
					.build();
		});
	}

	private static AnimationClip floatIdle() {
		return movementCycle(FLOAT, FLOAT, 4.5f, 36, false, phase -> {
			double bob = Math.sin(phase * 2.0);
			double sway = Math.sin(phase);
			double paddle = Math.sin(phase * 3.0);

			double paddleLeft = Math.sin(phase * 3.0 + 0.38);
			return Pose.builder()
					.pitch(Bone.BODY, 0.5f + 1.0f * (float) bob)
					.roll(Bone.BODY, 2.0f * (float) sway)
					.yaw(Bone.BODY, 1.5f * (float) Math.sin(phase + 0.5))
					.pitch(Bone.HEAD, -1.0f - 0.8f * (float) bob)
					.yaw(Bone.HEAD, 5.0f * (float) Math.sin(phase + 1.0))
					.roll(Bone.HEAD, -1.0f * (float) sway)
					.roll(Bone.RIGHT_ARM, 16.0f + 4.0f * (float) sway)
					.roll(Bone.LEFT_ARM, -16.0f - 3.4f * (float) sway)
					.pitch(Bone.RIGHT_ARM, -4.0f + 6.0f * (float) paddle)
					.pitch(Bone.LEFT_ARM, -4.0f - 5.2f * (float) paddleLeft)
					.pitch(Bone.RIGHT_LEG, 6.0f * (float) paddle)
					.pitch(Bone.LEFT_LEG, -5.4f * (float) paddleLeft)

					.offset(0.05f * (float) sway, -0.22f * (float) bob, 0.0f)
					.build();
		});
	}

	private static AnimationClip swimSurface() {
		return movementCycle(SWIM_SURFACE, SWIM, 1.6f, 32, false, phase -> {
			double stroke = Math.sin(phase);
			double drift = Math.sin(phase + 0.6);
			return Pose.builder()
					.roll(Bone.BODY, 3.0f * (float) stroke)
					.yaw(Bone.BODY, 2.0f * (float) drift)
					.pitch(Bone.BODY, 0.5f + 0.5f * (float) Math.sin(phase * 2.0))
					.roll(Bone.HEAD, -1.4f * (float) stroke)
					.yaw(Bone.HEAD, -1.6f * (float) drift)
					.pitch(Bone.HEAD, 1.0f)
					.offset(0.0f, -0.12f * (float) Math.sin(phase * 2.0), 0.0f)
					.build();
		});
	}

	private static AnimationClip swimUnder() {
		return movementCycle(SWIM_UNDER, SWIM_UNDER, 2.0f, 32, false, phase -> {
			double undulate = Math.sin(phase);
			double drift = Math.sin(phase + 0.8);
			return Pose.builder()
					.roll(Bone.BODY, 4.0f * (float) undulate)
					.yaw(Bone.BODY, 2.5f * (float) drift)
					.pitch(Bone.BODY, 1.5f + 1.0f * (float) Math.sin(phase * 2.0))
					.roll(Bone.HEAD, -1.8f * (float) undulate)
					.yaw(Bone.HEAD, -2.0f * (float) drift)
					.pitch(Bone.HEAD, 2.0f)
					.offset(0.0f, 0.14f * (float) Math.sin(phase * 2.0), 0.0f)
					.build();
		});
	}

	private static AnimationClip climb() {
		return movementCycle(CLIMB, CLIMB, 1.2f, 24, false, phase -> {
			double reach = Math.sin(phase);
			double sway = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, -2.0f + 1.0f * (float) sway)
					.roll(Bone.BODY, 1.5f * (float) reach)
					.yaw(Bone.BODY, 2.0f * (float) Math.sin(phase + 0.4))
					.pitch(Bone.RIGHT_ARM, -46.0f + 18.0f * (float) reach)
					.pitch(Bone.LEFT_ARM, -46.0f - 18.0f * (float) reach)
					.roll(Bone.RIGHT_ARM, 6.0f)
					.roll(Bone.LEFT_ARM, -6.0f)
					.pitch(Bone.RIGHT_LEG, 12.0f * (float) reach)
					.pitch(Bone.LEFT_LEG, -12.0f * (float) reach)
					.pitch(Bone.HEAD, -2.0f)
					.offset(0.0f, 0.08f * (float) sway, 0.0f)
					.build();
		});
	}

	private static AnimationClip crawl() {
		return movementCycle(CRAWL, CRAWL, 1.8f, 24, false, phase -> {
			double swing = Math.sin(phase);
			double bob = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 1.0f * (float) bob)
					.roll(Bone.BODY, 2.0f * (float) swing)
					.yaw(Bone.BODY, 1.5f * (float) Math.sin(phase + 0.5))
					.pitch(Bone.HEAD, -1.0f - 0.6f * (float) bob)
					.yaw(Bone.HEAD, 3.0f * (float) Math.sin(phase + 1.0))
					.roll(Bone.HEAD, -1.0f * (float) swing)
					.pitch(Bone.RIGHT_ARM, 8.0f * (float) swing)
					.pitch(Bone.LEFT_ARM, -8.0f * (float) swing)
					.pitch(Bone.RIGHT_LEG, 4.0f * (float) swing)
					.pitch(Bone.LEFT_LEG, -4.0f * (float) swing)
					.offset(0.0f, 0.07f * (float) Math.abs(swing), 0.0f)
					.build();
		});
	}

	private static AnimationClip elytra() {
		return movementCycle(ELYTRA, ELYTRA, 2.0f, 32, false, phase -> {
			double flutter = Math.sin(phase);
			double drift = Math.sin(phase * 2.0 + 0.6);
			double sway = Math.sin(phase * 0.5 + 1.2);
			return Pose.builder()
					.roll(Bone.BODY, 2.6f * (float) flutter)
					.yaw(Bone.BODY, 2.0f * (float) drift)
					.pitch(Bone.BODY, 1.2f * (float) sway)
					.pitch(Bone.HEAD, -2.0f + 1.6f * (float) drift)
					.yaw(Bone.HEAD, 4.0f * (float) flutter)
					.roll(Bone.HEAD, -1.5f * (float) flutter)
					.roll(Bone.RIGHT_ARM, 4.0f * (float) flutter)
					.roll(Bone.LEFT_ARM, -4.0f * (float) flutter)
					.pitch(Bone.RIGHT_ARM, 2.0f * (float) sway)
					.pitch(Bone.LEFT_ARM, 2.0f * (float) sway)
					.pitch(Bone.RIGHT_LEG, -2.0f + 1.2f * (float) flutter)
					.pitch(Bone.LEFT_LEG, -2.0f - 1.2f * (float) flutter)
					.roll(Bone.RIGHT_LEG, 2.0f * (float) sway)
					.roll(Bone.LEFT_LEG, -2.0f * (float) sway)
					.offset(0.0f, -0.25f * (float) drift, 0.0f)
					.build();
		});
	}

	private static AnimationClip elytraLand() {
		return AnimationClip.builder(ELYTRA_LAND, MotionCategory.MOVEMENT, 0.85f, false)
				.keyframe(0.0f, Pose.builder()

						.pitch(Bone.BODY, 40.0f)
						.pitch(Bone.HEAD, 18.0f)
						.pitch(Bone.RIGHT_ARM, -36.0f).pitch(Bone.LEFT_ARM, -36.0f)
						.roll(Bone.RIGHT_ARM, 40.0f).roll(Bone.LEFT_ARM, -40.0f)
						.pitch(Bone.RIGHT_LEG, -24.0f).pitch(Bone.LEFT_LEG, -24.0f)
						.offset(0.0f, 0.60f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.14f, Pose.builder()
						.pitch(Bone.BODY, 52.0f)
						.pitch(Bone.HEAD, 24.0f)
						.pitch(Bone.RIGHT_ARM, -52.0f).pitch(Bone.LEFT_ARM, -52.0f)
						.roll(Bone.RIGHT_ARM, 50.0f).roll(Bone.LEFT_ARM, -50.0f)
						.pitch(Bone.RIGHT_LEG, -34.0f).pitch(Bone.LEFT_LEG, -34.0f)
						.offset(0.0f, 1.75f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.32f, Pose.builder()
						.pitch(Bone.BODY, 18.0f)
						.pitch(Bone.HEAD, 4.0f)
						.pitch(Bone.RIGHT_ARM, -20.0f).pitch(Bone.LEFT_ARM, -20.0f)
						.roll(Bone.RIGHT_ARM, 30.0f).roll(Bone.LEFT_ARM, -30.0f)
						.pitch(Bone.RIGHT_LEG, -12.0f).pitch(Bone.LEFT_LEG, -12.0f)
						.offset(0.0f, -0.20f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.55f, Pose.builder()
						.pitch(Bone.BODY, 2.0f)
						.pitch(Bone.HEAD, 2.0f)
						.roll(Bone.RIGHT_ARM, 12.0f).roll(Bone.LEFT_ARM, -12.0f)
						.pitch(Bone.RIGHT_LEG, -3.0f).pitch(Bone.LEFT_LEG, -3.0f)
						.offset(0.0f, 0.12f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.85f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip fall() {
		return movementCycle(FALL, FALL, 1.4f, 32, false, phase -> {
			double flail = Math.sin(phase);
			double fast = Math.sin(phase * 2.0);
			double drift = Math.sin(phase + 0.7);
			return Pose.builder()
					.roll(Bone.RIGHT_ARM, 45.0f + 7.0f * (float) flail)
					.roll(Bone.LEFT_ARM, -45.0f - 7.0f * (float) flail)
					.pitch(Bone.RIGHT_ARM, 4.0f + 5.0f * (float) drift)
					.pitch(Bone.LEFT_ARM, 4.0f - 5.0f * (float) drift)
					.pitch(Bone.RIGHT_LEG, 8.0f * (float) fast)
					.pitch(Bone.LEFT_LEG, -8.0f * (float) fast)
					.roll(Bone.RIGHT_LEG, 5.0f + 2.0f * (float) flail)
					.roll(Bone.LEFT_LEG, -5.0f - 2.0f * (float) flail)
					.pitch(Bone.BODY, -1.5f + 0.8f * (float) fast)
					.yaw(Bone.BODY, 3.0f * (float) drift)
					.roll(Bone.BODY, 2.0f * (float) Math.sin(phase + 1.2))
					.pitch(Bone.HEAD, 4.0f + 1.0f * (float) fast)
					.yaw(Bone.HEAD, -2.0f * (float) drift)
					.roll(Bone.HEAD, 1.0f * (float) flail)
					.build();
		});
	}

	private static AnimationClip jump() {
		return AnimationClip.builder(JUMP, MotionCategory.MOVEMENT, 0.55f, false)
				.keyframe(0.0f, Pose.builder()
						.pitch(Bone.RIGHT_ARM, -8.0f).pitch(Bone.LEFT_ARM, -8.0f)
						.roll(Bone.RIGHT_ARM, 20.0f).roll(Bone.LEFT_ARM, -20.0f)
						.pitch(Bone.RIGHT_LEG, 2.0f).pitch(Bone.LEFT_LEG, 2.0f)
						.pitch(Bone.HEAD, -2.0f)
						.offset(0.0f, 0.10f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.10f, Pose.builder()
						.pitch(Bone.BODY, -1.0f)
						.pitch(Bone.RIGHT_ARM, -28.0f).pitch(Bone.LEFT_ARM, -28.0f)
						.roll(Bone.RIGHT_ARM, 32.0f).roll(Bone.LEFT_ARM, -32.0f)
						.pitch(Bone.RIGHT_LEG, 14.0f).pitch(Bone.LEFT_LEG, 14.0f)
						.pitch(Bone.HEAD, -5.0f)

						.offset(0.0f, -0.35f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.30f, Pose.builder()
						.pitch(Bone.RIGHT_ARM, -10.0f).pitch(Bone.LEFT_ARM, -10.0f)
						.roll(Bone.RIGHT_ARM, 16.0f).roll(Bone.LEFT_ARM, -16.0f)
						.pitch(Bone.RIGHT_LEG, 5.0f).pitch(Bone.LEFT_LEG, 5.0f)
						.offset(0.0f, -0.12f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.55f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip land() {
		return AnimationClip.builder(LAND, MotionCategory.MOVEMENT, 0.50f, false)
				.keyframe(0.0f, Pose.builder()
						.pitch(Bone.BODY, 1.5f)
						.roll(Bone.RIGHT_ARM, 28.0f).roll(Bone.LEFT_ARM, -28.0f)
						.pitch(Bone.RIGHT_ARM, 8.0f).pitch(Bone.LEFT_ARM, 8.0f)
						.pitch(Bone.HEAD, 4.0f)
						.offset(0.0f, 0.30f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.08f, Pose.builder()
						.pitch(Bone.BODY, 2.8f)
						.roll(Bone.RIGHT_ARM, 40.0f).roll(Bone.LEFT_ARM, -40.0f)
						.pitch(Bone.RIGHT_ARM, 14.0f).pitch(Bone.LEFT_ARM, 14.0f)
						.pitch(Bone.HEAD, 8.0f)

						.offset(0.0f, 1.35f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.18f, Pose.builder()
						.pitch(Bone.BODY, -0.8f)
						.roll(Bone.RIGHT_ARM, 20.0f).roll(Bone.LEFT_ARM, -20.0f)
						.pitch(Bone.RIGHT_ARM, -2.0f).pitch(Bone.LEFT_ARM, -2.0f)
						.pitch(Bone.HEAD, -2.0f)

						.offset(0.0f, -0.20f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.30f, Pose.builder()
						.pitch(Bone.BODY, 0.6f)
						.roll(Bone.RIGHT_ARM, 24.0f).roll(Bone.LEFT_ARM, -24.0f)
						.pitch(Bone.RIGHT_ARM, 4.0f).pitch(Bone.LEFT_ARM, 4.0f)
						.pitch(Bone.HEAD, 2.0f)
						.offset(0.0f, 0.12f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.50f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip brake() {
		return AnimationClip.builder(BRAKE, MotionCategory.MOVEMENT, 0.40f, false)
				.keyframe(0.0f, Pose.builder()
						.pitch(Bone.BODY, 1.8f)
						.pitch(Bone.HEAD, 2.5f)
						.pitch(Bone.RIGHT_ARM, -7.0f).pitch(Bone.LEFT_ARM, -7.0f)
						.roll(Bone.RIGHT_ARM, 10.0f).roll(Bone.LEFT_ARM, -10.0f)
						.offset(0.0f, 0.15f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.10f, Pose.builder()
						.pitch(Bone.BODY, 3.4f)
						.pitch(Bone.HEAD, 5.5f)
						.pitch(Bone.RIGHT_ARM, -14.0f).pitch(Bone.LEFT_ARM, -14.0f)
						.roll(Bone.RIGHT_ARM, 15.0f).roll(Bone.LEFT_ARM, -15.0f)
						.offset(0.0f, 0.45f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.22f, Pose.builder()
						.pitch(Bone.BODY, -0.9f)
						.pitch(Bone.HEAD, -1.8f)
						.pitch(Bone.RIGHT_ARM, 3.0f).pitch(Bone.LEFT_ARM, 3.0f)
						.roll(Bone.RIGHT_ARM, 5.0f).roll(Bone.LEFT_ARM, -5.0f)
						.offset(0.0f, -0.12f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.40f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip attack() {
		return oneShot(ATTACK, 0.34f,
				Pose.builder()
						.yaw(Bone.BODY, 5.0f)
						.yaw(Bone.HEAD, 4.0f)
						.pitch(Bone.RIGHT_ARM, -12.0f)
						.roll(Bone.LEFT_ARM, -6.0f)
						.offset(0.0f, 0.05f, 0.0f)
						.build(),
				Pose.builder()
						.yaw(Bone.BODY, -9.0f)
						.yaw(Bone.HEAD, -6.0f)
						.pitch(Bone.HEAD, 3.0f)
						.pitch(Bone.RIGHT_ARM, -24.0f)
						.roll(Bone.RIGHT_ARM, 10.0f)
						.pitch(Bone.LEFT_ARM, 8.0f)
						.offset(0.0f, 0.16f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip attackCrit() {
		return oneShot(ATTACK_CRIT, 0.40f,
				Pose.builder()
						.yaw(Bone.BODY, 9.0f)
						.pitch(Bone.BODY, -3.0f)
						.yaw(Bone.HEAD, 6.0f)
						.pitch(Bone.HEAD, -4.0f)
						.pitch(Bone.RIGHT_ARM, -26.0f)
						.roll(Bone.RIGHT_ARM, 8.0f)
						.pitch(Bone.LEFT_ARM, -10.0f)
						.offset(0.0f, -0.10f, 0.0f)
						.build(),
				Pose.builder()
						.yaw(Bone.BODY, -15.0f)
						.pitch(Bone.BODY, 5.0f)
						.yaw(Bone.HEAD, -10.0f)
						.pitch(Bone.HEAD, 6.0f)
						.pitch(Bone.RIGHT_ARM, -40.0f)
						.roll(Bone.RIGHT_ARM, 14.0f)
						.pitch(Bone.LEFT_ARM, 12.0f)
						.offset(0.0f, 0.28f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip attackSweep() {
		return oneShot(ATTACK_SWEEP, 0.38f,
				Pose.builder()
						.yaw(Bone.BODY, 22.0f)
						.yaw(Bone.HEAD, 14.0f)
						.pitch(Bone.RIGHT_ARM, -10.0f)
						.roll(Bone.RIGHT_ARM, 14.0f)
						.roll(Bone.LEFT_ARM, -8.0f)
						.offset(0.0f, 0.05f, 0.0f)
						.build(),
				Pose.builder()
						.yaw(Bone.BODY, -28.0f)
						.yaw(Bone.HEAD, -18.0f)
						.pitch(Bone.BODY, 2.0f)
						.pitch(Bone.RIGHT_ARM, -18.0f)
						.roll(Bone.RIGHT_ARM, -16.0f)
						.pitch(Bone.LEFT_ARM, 8.0f)
						.offset(0.0f, 0.12f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip mine() {
		return hold(MINE, 0.70f, phase -> {
			double swing = Math.sin(phase);
			double bob = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 2.5f + 1.0f * (float) bob)
					.yaw(Bone.BODY, 2.0f * (float) swing)
					.pitch(Bone.HEAD, 4.0f - 1.2f * (float) bob)
					.yaw(Bone.HEAD, -1.5f * (float) swing)
					.pitch(Bone.RIGHT_ARM, -4.0f + 6.0f * (float) swing)
					.pitch(Bone.LEFT_ARM, -2.0f - 3.0f * (float) swing)
					.pitch(Bone.RIGHT_LEG, 2.0f * (float) swing)
					.pitch(Bone.LEFT_LEG, -2.0f * (float) swing)
					.offset(0.0f, 0.05f * (float) Math.abs(swing), 0.0f)
					.build();
		});
	}

	private static AnimationClip place() {
		return oneShot(PLACE, 0.32f,
				Pose.builder()
						.pitch(Bone.BODY, 2.0f)
						.pitch(Bone.HEAD, 4.0f)
						.pitch(Bone.RIGHT_ARM, -10.0f)
						.offset(0.0f, 0.10f, 0.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 5.0f)
						.pitch(Bone.HEAD, 8.0f)
						.pitch(Bone.RIGHT_ARM, -22.0f)
						.roll(Bone.RIGHT_ARM, 5.0f)
						.offset(0.0f, 0.28f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip interact() {
		return oneShot(INTERACT, 0.30f,
				Pose.builder()
						.pitch(Bone.RIGHT_ARM, -14.0f)
						.pitch(Bone.HEAD, 3.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 2.5f)
						.pitch(Bone.RIGHT_ARM, -26.0f)
						.roll(Bone.RIGHT_ARM, 4.0f)
						.pitch(Bone.HEAD, 5.0f)
						.offset(0.0f, 0.12f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip containerOpen() {
		return oneShot(CONTAINER_OPEN, 0.72f,
				Pose.builder()
						.pitch(Bone.RIGHT_ARM, -18.0f)
						.pitch(Bone.BODY, 2.0f)
						.pitch(Bone.HEAD, 2.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 11.0f)
						.pitch(Bone.HEAD, 7.0f)
						.pitch(Bone.RIGHT_ARM, -34.0f)
						.yaw(Bone.RIGHT_ARM, 6.0f)
						.pitch(Bone.LEFT_ARM, -8.0f)
						.offset(0.0f, 0.16f, 0.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 4.0f)
						.pitch(Bone.HEAD, 2.0f)
						.pitch(Bone.RIGHT_ARM, -10.0f)
						.offset(0.0f, 0.04f, 0.0f)
						.build());
	}

	private static AnimationClip eat() {
		return hold(EAT, 0.90f, phase -> {
			double bite = Math.sin(phase);
			double chew = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 1.2f + 0.6f * (float) chew)
					.pitch(Bone.HEAD, 5.0f + 2.5f * (float) bite)
					.yaw(Bone.HEAD, 1.5f * (float) chew)
					.pitch(Bone.RIGHT_ARM, -3.0f + 2.0f * (float) bite)
					.pitch(Bone.LEFT_ARM, -1.0f - 1.5f * (float) bite)
					.offset(0.0f, 0.04f * (float) chew, 0.0f)
					.build();
		});
	}

	private static AnimationClip drink() {
		return hold(DRINK, 1.10f, phase -> {
			double sip = Math.sin(phase);
			double settle = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, -1.5f - 0.8f * (float) sip)
					.pitch(Bone.HEAD, -8.0f - 3.0f * (float) sip)
					.yaw(Bone.HEAD, 1.0f * (float) settle)
					.pitch(Bone.RIGHT_ARM, -4.0f + 3.0f * (float) sip)
					.pitch(Bone.LEFT_ARM, -1.0f)
					.offset(0.0f, -0.05f * (float) sip, 0.0f)
					.build();
		});
	}

	private static AnimationClip block() {
		return hold(BLOCK, 1.00f, phase -> {
			double brace = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 4.0f + 0.8f * (float) breath)
					.yaw(Bone.BODY, 4.0f + 0.6f * (float) brace)
					.pitch(Bone.HEAD, 3.0f - 0.5f * (float) breath)
					.yaw(Bone.HEAD, -2.0f)
					.pitch(Bone.RIGHT_ARM, -6.0f + 1.0f * (float) brace)
					.pitch(Bone.LEFT_ARM, -8.0f - 1.0f * (float) brace)
					.roll(Bone.LEFT_ARM, -4.0f)
					.pitch(Bone.RIGHT_LEG, 2.0f)
					.pitch(Bone.LEFT_LEG, -2.0f)
					.offset(0.0f, 0.08f * (float) Math.abs(brace), 0.0f)
					.build();
		});
	}

	private static AnimationClip bow() {
		return hold(BOW, 1.00f, phase -> {
			double breath = Math.sin(phase);
			double drift = Math.sin(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.BODY, 2.0f + 0.5f * (float) drift)
					.pitch(Bone.BODY, 0.5f + 0.25f * (float) breath)
					.yaw(Bone.HEAD, -1.8f - 0.35f * (float) drift)
					.pitch(Bone.HEAD, 0.3f - 0.15f * (float) breath)
					.offset(0.0f, 0.015f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip bowDraw() {
		return AnimationClip.builder(BOW_DRAW, MotionCategory.INTERACTION, 0.45f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.12f, Pose.builder()
						.pitch(Bone.LEFT_ARM, -16.0f)
						.roll(Bone.LEFT_ARM, -10.0f)
						.yaw(Bone.LEFT_ARM, 14.0f)
						.yaw(Bone.BODY, -4.0f)
						.pitch(Bone.HEAD, 2.0f)
						.yaw(Bone.HEAD, 3.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.26f, Pose.builder()
						.pitch(Bone.LEFT_ARM, -7.0f)
						.roll(Bone.LEFT_ARM, -3.0f)
						.yaw(Bone.LEFT_ARM, 4.0f)
						.yaw(Bone.BODY, -1.0f)
						.pitch(Bone.HEAD, 1.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.45f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip bowShoot() {
		return oneShot(BOW_SHOOT, 0.30f,
				Pose.builder()
						.pitch(Bone.BODY, -3.0f)
						.yaw(Bone.BODY, 1.5f)
						.pitch(Bone.HEAD, -1.5f)
						.offset(0.0f, -0.05f, 0.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, -1.0f)
						.offset(0.0f, -0.015f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip crossbowCharge() {
		return hold(CROSSBOW_CHARGE, 0.90f, phase -> {
			double breath = Math.sin(phase);
			double settle = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 1.0f + 0.25f * (float) breath)
					.yaw(Bone.BODY, 1.2f + 0.3f * (float) settle)
					.pitch(Bone.HEAD, 1.0f - 0.2f * (float) breath)
					.yaw(Bone.HEAD, -0.8f * (float) settle)
					.offset(0.0f, 0.02f * (float) Math.abs(settle), 0.0f)
					.build();
		});
	}

	private static AnimationClip crossbowShoot() {
		return oneShot(CROSSBOW_SHOOT, 0.28f,
				Pose.builder()
						.pitch(Bone.BODY, -3.0f)
						.pitch(Bone.HEAD, -2.0f)
						.pitch(Bone.RIGHT_ARM, 4.0f)
						.pitch(Bone.LEFT_ARM, 4.0f)
						.offset(0.0f, -0.08f, 0.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, -1.0f)
						.pitch(Bone.RIGHT_ARM, 1.0f)
						.pitch(Bone.LEFT_ARM, 1.0f)
						.offset(0.0f, -0.03f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip tridentCharge() {
		return hold(TRIDENT_CHARGE, 0.85f, phase -> {
			double wind = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.BODY, 3.0f + 0.6f * (float) wind)
					.pitch(Bone.BODY, -0.5f + 0.25f * (float) breath)
					.yaw(Bone.HEAD, -2.2f - 0.3f * (float) wind)
					.pitch(Bone.HEAD, -0.3f)
					.offset(0.0f, -0.015f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip tridentThrow() {
		return oneShot(TRIDENT_THROW, 0.38f,
				Pose.builder()
						.yaw(Bone.BODY, 12.0f)
						.yaw(Bone.HEAD, -8.0f)
						.pitch(Bone.RIGHT_ARM, -18.0f)
						.roll(Bone.RIGHT_ARM, 14.0f)
						.build(),
				Pose.builder()
						.yaw(Bone.BODY, -10.0f)
						.yaw(Bone.HEAD, 6.0f)
						.pitch(Bone.BODY, 2.0f)
						.pitch(Bone.RIGHT_ARM, -30.0f)
						.roll(Bone.RIGHT_ARM, 6.0f)
						.pitch(Bone.LEFT_ARM, 8.0f)
						.offset(0.0f, 0.12f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip tridentSpin() {
		return hold(TRIDENT_SPIN, 0.35f, phase -> {
			double spin = Math.sin(phase);
			double fast = Math.sin(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.BODY, 8.0f * (float) spin)
					.roll(Bone.BODY, 3.0f * (float) fast)
					.yaw(Bone.HEAD, -5.0f * (float) spin)
					.pitch(Bone.RIGHT_ARM, -8.0f + 5.0f * (float) fast)
					.pitch(Bone.LEFT_ARM, -4.0f - 5.0f * (float) fast)
					.pitch(Bone.RIGHT_LEG, 3.0f * (float) spin)
					.pitch(Bone.LEFT_LEG, -3.0f * (float) spin)
					.build();
		});
	}

	private static AnimationClip spyglass() {
		return hold(SPYGLASS, 1.50f, phase -> {
			double breath = Math.sin(phase);
			double drift = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 0.8f + 0.3f * (float) breath)
					.yaw(Bone.BODY, 1.0f * (float) drift)
					.pitch(Bone.HEAD, 0.5f - 0.3f * (float) breath)
					.yaw(Bone.HEAD, 0.8f * (float) drift)
					.pitch(Bone.RIGHT_ARM, -2.0f + 0.8f * (float) breath)
					.pitch(Bone.LEFT_ARM, -1.0f)
					.offset(0.0f, 0.02f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip tootHorn() {
		return hold(TOOT_HORN, 0.85f, phase -> {
			double blow = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, -2.0f - 0.4f * (float) blow)
					.pitch(Bone.HEAD, -5.0f - 1.2f * (float) blow)
					.yaw(Bone.HEAD, 0.6f * (float) breath)
					.pitch(Bone.RIGHT_ARM, -1.5f + 0.8f * (float) blow)
					.offset(0.0f, -0.025f * (float) blow, 0.0f)
					.build();
		});
	}

	private static AnimationClip brush() {
		return hold(BRUSH, 0.60f, phase -> {
			double stroke = Math.sin(phase);
			double bob = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 2.2f + 0.6f * (float) bob)
					.yaw(Bone.BODY, 1.2f * (float) stroke)
					.pitch(Bone.HEAD, 4.5f - 0.7f * (float) bob)
					.yaw(Bone.HEAD, -0.6f * (float) stroke)
					.pitch(Bone.RIGHT_ARM, -1.5f + 1.5f * (float) stroke)
					.offset(0.0f, 0.025f * (float) Math.abs(stroke), 0.0f)
					.build();
		});
	}

	private static AnimationClip fishingCast() {
		return oneShot(FISHING_CAST, 0.48f,
				Pose.builder()
						.pitch(Bone.BODY, -1.0f)
						.yaw(Bone.BODY, 4.0f)
						.pitch(Bone.RIGHT_ARM, 10.0f)
						.roll(Bone.RIGHT_ARM, 8.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 3.0f)
						.yaw(Bone.BODY, -3.0f)
						.pitch(Bone.RIGHT_ARM, -26.0f)
						.roll(Bone.RIGHT_ARM, 4.0f)
						.pitch(Bone.HEAD, 3.0f)
						.offset(0.0f, 0.10f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip fishingReel() {
		return hold(FISHING_REEL, 1.00f, phase -> {
			double pull = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, -1.6f - 0.5f * (float) pull)
					.yaw(Bone.BODY, 1.5f)
					.pitch(Bone.HEAD, -0.6f)
					.pitch(Bone.RIGHT_ARM, -2.0f + 1.5f * (float) pull)
					.roll(Bone.RIGHT_ARM, 2.5f)
					.offset(0.0f, -0.02f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip bucket() {
		return oneShot(BUCKET, 0.42f,
				Pose.builder()
						.pitch(Bone.BODY, 1.0f)
						.pitch(Bone.HEAD, 4.0f)
						.pitch(Bone.RIGHT_ARM, -8.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 5.0f)
						.pitch(Bone.HEAD, 9.0f)
						.pitch(Bone.RIGHT_ARM, -22.0f)
						.roll(Bone.RIGHT_ARM, 5.0f)
						.pitch(Bone.RIGHT_LEG, 2.0f)
						.pitch(Bone.LEFT_LEG, -2.0f)
						.offset(0.0f, 0.24f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip throwItem() {
		return oneShot(THROW, 0.36f,
				Pose.builder()
						.yaw(Bone.BODY, 7.0f)
						.pitch(Bone.RIGHT_ARM, 8.0f)
						.roll(Bone.RIGHT_ARM, 10.0f)
						.pitch(Bone.HEAD, -2.0f)
						.build(),
				Pose.builder()
						.yaw(Bone.BODY, -8.0f)
						.yaw(Bone.HEAD, 5.0f)
						.pitch(Bone.BODY, 2.5f)
						.pitch(Bone.RIGHT_ARM, -30.0f)
						.roll(Bone.RIGHT_ARM, 4.0f)
						.pitch(Bone.LEFT_ARM, 6.0f)
						.offset(0.0f, 0.10f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip firework() {
		return oneShot(FIREWORK, 0.38f,
				Pose.builder()
						.pitch(Bone.RIGHT_ARM, -20.0f)
						.roll(Bone.RIGHT_ARM, 8.0f)
						.pitch(Bone.HEAD, -4.0f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, -2.0f)
						.pitch(Bone.RIGHT_ARM, -46.0f)
						.roll(Bone.RIGHT_ARM, 12.0f)
						.pitch(Bone.HEAD, -10.0f)
						.offset(0.0f, -0.08f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip leash() {
		return oneShot(LEASH, 0.34f,
				Pose.builder()
						.pitch(Bone.RIGHT_ARM, -12.0f)
						.pitch(Bone.HEAD, 2.0f)
						.build(),
				Pose.builder()
						.yaw(Bone.BODY, 4.0f)
						.pitch(Bone.RIGHT_ARM, -28.0f)
						.roll(Bone.RIGHT_ARM, 5.0f)
						.pitch(Bone.HEAD, 4.0f)
						.offset(0.0f, 0.08f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip bundle() {
		return hold(BUNDLE, 0.80f, phase -> {
			double open = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 2.0f + 0.5f * (float) breath)
					.pitch(Bone.HEAD, 6.0f + 1.0f * (float) open)
					.pitch(Bone.RIGHT_ARM, -8.0f + 2.0f * (float) open)
					.pitch(Bone.LEFT_ARM, -8.0f - 2.0f * (float) open)
					.roll(Bone.RIGHT_ARM, 5.0f)
					.roll(Bone.LEFT_ARM, -5.0f)
					.offset(0.0f, 0.04f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip spear() {
		return hold(SPEAR, 1.00f, phase -> {
			double ready = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.BODY, 2.5f + 0.45f * (float) ready)
					.pitch(Bone.BODY, 0.4f + 0.2f * (float) breath)
					.yaw(Bone.HEAD, -1.8f - 0.3f * (float) ready)
					.pitch(Bone.HEAD, 0.2f)
					.offset(0.0f, 0.012f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip spearThrust() {
		return AnimationClip.builder(SPEAR_THRUST, MotionCategory.INTERACTION, 0.36f, false)
				.keyframe(0.0f, Pose.builder()
						.yaw(Bone.BODY, 6.0f)
						.pitch(Bone.BODY, -1.0f)
						.yaw(Bone.HEAD, -3.0f)
						.pitch(Bone.RIGHT_ARM, -8.0f)
						.roll(Bone.RIGHT_ARM, 3.0f)
						.offset(0.0f, 0.02f, 0.04f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.14f, Pose.builder()
						.yaw(Bone.BODY, -7.0f)
						.pitch(Bone.BODY, 3.0f)
						.yaw(Bone.HEAD, 3.0f)
						.pitch(Bone.RIGHT_ARM, -16.0f)
						.roll(Bone.RIGHT_ARM, 1.0f)
						.pitch(Bone.LEFT_ARM, -4.0f)
						.offset(0.0f, 0.04f, -0.14f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.24f, Pose.builder()
						.yaw(Bone.BODY, -2.0f)
						.pitch(Bone.BODY, 1.0f)
						.pitch(Bone.RIGHT_ARM, -5.0f)
						.offset(0.0f, 0.01f, -0.04f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.36f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip maceSmash() {
		return AnimationClip.builder(MACE_SMASH, MotionCategory.INTERACTION, 0.42f, false)
				.keyframe(0.0f, Pose.builder()
						.pitch(Bone.BODY, -3.0f)
						.pitch(Bone.HEAD, -2.5f)
						.pitch(Bone.RIGHT_ARM, -20.0f)
						.roll(Bone.RIGHT_ARM, 6.0f)
						.pitch(Bone.LEFT_ARM, -5.0f)
						.offset(0.0f, -0.06f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.12f, Pose.builder()
						.pitch(Bone.BODY, 2.0f)
						.pitch(Bone.HEAD, 1.0f)
						.pitch(Bone.RIGHT_ARM, -6.0f)
						.roll(Bone.RIGHT_ARM, 2.0f)
						.offset(0.0f, 0.02f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.22f, Pose.builder()
						.pitch(Bone.BODY, 6.0f)
						.pitch(Bone.HEAD, 4.0f)
						.pitch(Bone.RIGHT_ARM, 7.0f)
						.pitch(Bone.LEFT_ARM, 2.0f)
						.offset(0.0f, 0.12f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.42f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip maceLand() {
		return AnimationClip.builder(MACE_LAND, MotionCategory.MOVEMENT, 0.68f, false)
				.keyframe(0.0f, Pose.builder()
						.pitch(Bone.BODY, -5.0f)
						.pitch(Bone.HEAD, -6.0f)
						.pitch(Bone.RIGHT_ARM, -110.0f)
						.roll(Bone.RIGHT_ARM, 8.0f)
						.pitch(Bone.LEFT_ARM, -82.0f)
						.roll(Bone.LEFT_ARM, -8.0f)
						.pitch(Bone.RIGHT_LEG, -10.0f)
						.pitch(Bone.LEFT_LEG, -10.0f)
						.offset(0.0f, -0.15f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.18f, Pose.builder()
						.pitch(Bone.BODY, 19.0f)
						.pitch(Bone.HEAD, 11.0f)
						.pitch(Bone.RIGHT_ARM, 14.0f)
						.pitch(Bone.LEFT_ARM, 6.0f)
						.pitch(Bone.RIGHT_LEG, 7.0f)
						.pitch(Bone.LEFT_LEG, 7.0f)
						.offset(0.0f, 1.60f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.36f, Pose.builder()
						.pitch(Bone.BODY, 7.0f)
						.pitch(Bone.HEAD, 4.0f)
						.pitch(Bone.RIGHT_ARM, -4.0f)
						.pitch(Bone.LEFT_ARM, -2.0f)
						.pitch(Bone.RIGHT_LEG, 2.0f)
						.pitch(Bone.LEFT_LEG, 2.0f)
						.offset(0.0f, 0.30f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.68f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip hurtFront() {
		return oneShot(HURT_FRONT, 0.46f,
				Pose.builder()
						.pitch(Bone.BODY, -9.0f)
						.pitch(Bone.HEAD, -7.0f)
						.yaw(Bone.BODY, 3.0f)
						.yaw(Bone.HEAD, 2.0f)
						.pitch(Bone.RIGHT_ARM, -8.0f)
						.pitch(Bone.LEFT_ARM, -8.0f)
						.roll(Bone.RIGHT_ARM, 8.0f)
						.roll(Bone.LEFT_ARM, -8.0f)
						.offset(0.0f, 0.10f, 0.16f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 2.5f)
						.pitch(Bone.HEAD, 3.0f)
						.pitch(Bone.RIGHT_ARM, 3.0f)
						.pitch(Bone.LEFT_ARM, 3.0f)
						.offset(0.0f, 0.0f, -0.04f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip hurtBack() {
		return oneShot(HURT_BACK, 0.46f,
				Pose.builder()
						.pitch(Bone.BODY, 10.0f)
						.pitch(Bone.HEAD, 8.0f)
						.yaw(Bone.BODY, -2.0f)
						.pitch(Bone.RIGHT_ARM, -14.0f)
						.pitch(Bone.LEFT_ARM, -14.0f)
						.roll(Bone.RIGHT_ARM, 14.0f)
						.roll(Bone.LEFT_ARM, -14.0f)
						.offset(0.0f, 0.08f, -0.16f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, -2.0f)
						.pitch(Bone.HEAD, -2.5f)
						.pitch(Bone.RIGHT_ARM, 4.0f)
						.pitch(Bone.LEFT_ARM, 4.0f)
						.offset(0.0f, 0.0f, 0.04f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip hurtSide() {
		return oneShot(HURT_SIDE, 0.44f,
				Pose.builder()
						.roll(Bone.BODY, 10.0f)
						.roll(Bone.HEAD, -7.0f)
						.yaw(Bone.HEAD, 4.0f)
						.pitch(Bone.RIGHT_ARM, -6.0f)
						.roll(Bone.RIGHT_ARM, 16.0f)
						.roll(Bone.LEFT_ARM, -6.0f)
						.offset(0.14f, 0.06f, 0.0f)
						.build(),
				Pose.builder()
						.roll(Bone.BODY, -2.5f)
						.roll(Bone.HEAD, 2.0f)
						.roll(Bone.RIGHT_ARM, 4.0f)
						.roll(Bone.LEFT_ARM, -2.0f)
						.offset(-0.03f, 0.0f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip shieldHit() {
		return oneShot(SHIELD_HIT, 0.30f,
				Pose.builder()
						.pitch(Bone.BODY, -4.0f)
						.pitch(Bone.HEAD, -2.0f)
						.pitch(Bone.RIGHT_ARM, 9.0f)
						.pitch(Bone.LEFT_ARM, 9.0f)
						.roll(Bone.RIGHT_ARM, -4.0f)
						.roll(Bone.LEFT_ARM, 4.0f)
						.offset(0.0f, 0.06f, 0.10f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 1.5f)
						.pitch(Bone.RIGHT_ARM, -2.0f)
						.pitch(Bone.LEFT_ARM, -2.0f)
						.offset(0.0f, 0.0f, -0.02f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip explosionGuard() {
		return oneShot(EXPLOSION_GUARD, 0.52f,
				Pose.builder()
						.pitch(Bone.BODY, 7.0f)
						.pitch(Bone.HEAD, 9.0f)
						.pitch(Bone.RIGHT_ARM, -32.0f)
						.pitch(Bone.LEFT_ARM, -32.0f)
						.roll(Bone.RIGHT_ARM, 22.0f)
						.roll(Bone.LEFT_ARM, -22.0f)
						.offset(0.0f, 0.22f, 0.05f)
						.build(),
				Pose.builder()
						.pitch(Bone.BODY, 3.0f)
						.pitch(Bone.HEAD, 4.0f)
						.pitch(Bone.RIGHT_ARM, -14.0f)
						.pitch(Bone.LEFT_ARM, -14.0f)
						.offset(0.0f, 0.08f, 0.0f)
						.build(),
				Pose.ZERO);
	}

	private static AnimationClip emoteWave() {
		return AnimationClip.builder(EMOTE_WAVE, MotionCategory.INTERACTION, 3.0f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.30f, wavePose(2.0f, -8.0f, 0.45f), Easing.SINE_IN_OUT)
				.keyframe(0.52f, wavePose(16.0f, -13.0f, 1.0f), Easing.SINE_IN_OUT)
				.keyframe(0.74f, wavePose(-13.0f, -8.0f, 1.0f), Easing.SINE_IN_OUT)
				.keyframe(0.96f, wavePose(16.0f, -13.0f, 1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.18f, wavePose(-13.0f, -8.0f, 1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.40f, wavePose(16.0f, -13.0f, 1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.62f, wavePose(-13.0f, -8.0f, 1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.84f, wavePose(14.0f, -11.0f, 1.0f), Easing.SINE_IN_OUT)
				.keyframe(2.12f, wavePose(-2.0f, -5.0f, 0.55f), Easing.SINE_IN_OUT)
				.keyframe(2.48f, waveLowerPose(), Easing.SINE_IN_OUT)
				.keyframe(3.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static Pose wavePose(float handSwing, float headYaw, float lift) {
		return Pose.builder()

				.pitch(Bone.RIGHT_ARM, -145.0f - 4.0f * lift)

				.roll(Bone.RIGHT_ARM, -30.0f + handSwing)
				.yaw(Bone.RIGHT_ARM, 4.0f)
				.pitch(Bone.LEFT_ARM, 2.0f)
				.roll(Bone.LEFT_ARM, -3.0f)
				.pitch(Bone.HEAD, -5.0f)
				.yaw(Bone.HEAD, headYaw)
				.roll(Bone.HEAD, 3.0f * lift)
				.pitch(Bone.BODY, -2.0f)
				.yaw(Bone.BODY, headYaw * 0.25f)
				.pitch(Bone.RIGHT_LEG, -2.0f * lift)
				.pitch(Bone.LEFT_LEG, 2.0f * lift)
				.offset(0.0f, -0.04f * lift, 0.0f)
				.build();
	}

	private static Pose waveLowerPose() {
		return Pose.builder()
				.pitch(Bone.RIGHT_ARM, -78.0f)
				.roll(Bone.RIGHT_ARM, 4.0f)
				.pitch(Bone.HEAD, -2.0f)
				.yaw(Bone.HEAD, -3.0f)
				.pitch(Bone.BODY, -1.0f)
				.build();
	}

	private static AnimationClip emoteClap() {
		return AnimationClip.builder(EMOTE_CLAP, MotionCategory.INTERACTION, 3.0f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.20f, clapPose(0.10f), Easing.SINE_IN_OUT)
				.keyframe(0.30f, clapPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(0.42f, clapPose(0.18f), Easing.SINE_IN_OUT)
				.keyframe(0.54f, clapPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(0.66f, clapPose(0.18f), Easing.SINE_IN_OUT)
				.keyframe(0.78f, clapPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(0.90f, clapPose(0.18f), Easing.SINE_IN_OUT)
				.keyframe(1.02f, clapPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.14f, clapPose(0.18f), Easing.SINE_IN_OUT)
				.keyframe(1.26f, clapPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.38f, clapPose(0.18f), Easing.SINE_IN_OUT)
				.keyframe(1.50f, clapPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.62f, clapPose(0.18f), Easing.SINE_IN_OUT)
				.keyframe(1.74f, clapPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.86f, clapPose(0.18f), Easing.SINE_IN_OUT)
				.keyframe(1.98f, clapPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(2.14f, clapPose(0.22f), Easing.SINE_IN_OUT)
				.keyframe(2.46f, clapPose(0.08f), Easing.SINE_IN_OUT)
				.keyframe(3.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static Pose clapPose(float amount) {
		return Pose.builder()
				.pitch(Bone.RIGHT_ARM, -78.0f - 10.0f * amount)
				.yaw(Bone.RIGHT_ARM, -(12.0f + 14.0f * amount))
				.roll(Bone.RIGHT_ARM, 3.0f * amount)
				.pitch(Bone.LEFT_ARM, -78.0f - 10.0f * amount)
				.yaw(Bone.LEFT_ARM, 12.0f + 14.0f * amount)
				.roll(Bone.LEFT_ARM, -3.0f * amount)
				.pitch(Bone.BODY, 2.5f * amount)
				.pitch(Bone.HEAD, 3.0f * amount)
				.offset(0.0f, 0.05f * amount, 0.0f)
				.build();
	}

	private static AnimationClip emoteAngry() {
		return AnimationClip.builder(EMOTE_ANGRY, MotionCategory.INTERACTION, 3.0f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.30f, angryLiftPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(0.55f, angryStompPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(0.72f, angryRecoilPose(0.55f), Easing.SINE_IN_OUT)
				.keyframe(0.95f, angryDenyPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.25f, angryDenyPose(-1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.55f, angryDenyPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.85f, angryDenyPose(-1.0f), Easing.SINE_IN_OUT)
				.keyframe(2.15f, angryDenyPose(0.8f), Easing.SINE_IN_OUT)
				.keyframe(2.45f, angryDenyPose(-0.6f), Easing.SINE_IN_OUT)
				.keyframe(2.70f, angrySettlePose(), Easing.SINE_IN_OUT)
				.keyframe(3.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static Pose angryLiftPose(float amount) {
		return Pose.builder()
				.pitch(Bone.BODY, -5.0f * amount)
				.pitch(Bone.HEAD, -12.0f * amount)
				.pitch(Bone.RIGHT_ARM, -70.0f * amount)
				.pitch(Bone.LEFT_ARM, -70.0f * amount)
				.roll(Bone.RIGHT_ARM, 12.0f * amount)
				.roll(Bone.LEFT_ARM, -12.0f * amount)
				.pitch(Bone.RIGHT_LEG, -55.0f * amount)
				.pitch(Bone.LEFT_LEG, 4.0f * amount)
				.offset(0.0f, 0.10f * amount, 0.0f)
				.build();
	}

	private static Pose angryStompPose(float amount) {
		return Pose.builder()
				.pitch(Bone.BODY, 8.0f * amount)
				.pitch(Bone.HEAD, 10.0f * amount)
				.pitch(Bone.RIGHT_ARM, 24.0f * amount)
				.pitch(Bone.LEFT_ARM, 24.0f * amount)
				.roll(Bone.RIGHT_ARM, 16.0f * amount)
				.roll(Bone.LEFT_ARM, -16.0f * amount)
				.pitch(Bone.RIGHT_LEG, 8.0f * amount)
				.pitch(Bone.LEFT_LEG, -4.0f * amount)
				.offset(0.0f, 0.42f * amount, 0.0f)
				.build();
	}

	private static Pose angryRecoilPose(float amount) {
		return Pose.builder()
				.pitch(Bone.BODY, 2.0f * amount)
				.pitch(Bone.HEAD, 2.0f * amount)
				.pitch(Bone.RIGHT_ARM, -8.0f * amount)
				.pitch(Bone.LEFT_ARM, -8.0f * amount)
				.roll(Bone.RIGHT_ARM, 8.0f * amount)
				.roll(Bone.LEFT_ARM, -8.0f * amount)
				.pitch(Bone.RIGHT_LEG, -2.0f * amount)
				.offset(0.0f, -0.04f * amount, 0.0f)
				.build();
	}

	private static Pose angryDenyPose(float direction) {
		return Pose.builder()
				.yaw(Bone.HEAD, 18.0f * direction)
				.roll(Bone.HEAD, 4.0f * direction)
				.yaw(Bone.BODY, 4.0f * direction)
				.pitch(Bone.BODY, 4.0f)
				.pitch(Bone.RIGHT_ARM, -46.0f)
				.pitch(Bone.LEFT_ARM, -46.0f)
				.roll(Bone.RIGHT_ARM, 18.0f)
				.roll(Bone.LEFT_ARM, -18.0f)
				.yaw(Bone.RIGHT_ARM, -6.0f * direction)
				.yaw(Bone.LEFT_ARM, 6.0f * direction)
				.offset(0.0f, 0.06f, 0.0f)
				.build();
	}

	private static Pose angrySettlePose() {
		return Pose.builder()
				.pitch(Bone.BODY, 3.0f)
				.pitch(Bone.HEAD, 2.0f)
				.pitch(Bone.RIGHT_ARM, -14.0f)
				.pitch(Bone.LEFT_ARM, -14.0f)
				.roll(Bone.RIGHT_ARM, 8.0f)
				.roll(Bone.LEFT_ARM, -8.0f)
				.build();
	}

	private static AnimationClip emoteCelebrate() {
		return AnimationClip.builder(EMOTE_CELEBRATE, MotionCategory.INTERACTION, 3.0f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.22f, celebrateDownPose(0.30f), Easing.SINE_IN_OUT)
				.keyframe(0.42f, celebrateUpPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(0.58f, celebrateDownPose(0.55f), Easing.SINE_IN_OUT)
				.keyframe(0.78f, celebrateUpPose(0.95f), Easing.SINE_IN_OUT)
				.keyframe(0.95f, celebrateDownPose(0.55f), Easing.SINE_IN_OUT)
				.keyframe(1.15f, celebrateUpPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(1.32f, celebrateDownPose(0.55f), Easing.SINE_IN_OUT)
				.keyframe(1.52f, celebrateUpPose(0.92f), Easing.SINE_IN_OUT)
				.keyframe(1.70f, celebrateDownPose(0.50f), Easing.SINE_IN_OUT)
				.keyframe(1.92f, celebrateUpPose(1.0f), Easing.SINE_IN_OUT)
				.keyframe(2.10f, celebrateDownPose(0.55f), Easing.SINE_IN_OUT)
				.keyframe(2.32f, celebrateUpPose(0.85f), Easing.SINE_IN_OUT)
				.keyframe(2.55f, celebrateDownPose(0.35f), Easing.SINE_IN_OUT)
				.keyframe(3.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static Pose celebrateUpPose(float amount) {
		return Pose.builder()

				.pitch(Bone.RIGHT_ARM, -150.0f * amount)
				.pitch(Bone.LEFT_ARM, -150.0f * amount)

				.roll(Bone.RIGHT_ARM, -34.0f * amount)
				.roll(Bone.LEFT_ARM, 34.0f * amount)
				.yaw(Bone.RIGHT_ARM, 10.0f * amount)
				.yaw(Bone.LEFT_ARM, -10.0f * amount)
				.pitch(Bone.HEAD, -10.0f * amount)
				.pitch(Bone.BODY, -4.0f * amount)
				.pitch(Bone.RIGHT_LEG, -4.0f * amount)
				.pitch(Bone.LEFT_LEG, -4.0f * amount)
				.offset(0.0f, -2.40f * amount, 0.0f)
				.build();
	}

	private static Pose celebrateDownPose(float amount) {
		return Pose.builder()

				.pitch(Bone.RIGHT_ARM, -108.0f * amount)
				.pitch(Bone.LEFT_ARM, -108.0f * amount)
				.roll(Bone.RIGHT_ARM, -24.0f * amount)
				.roll(Bone.LEFT_ARM, 24.0f * amount)
				.yaw(Bone.RIGHT_ARM, 8.0f * amount)
				.yaw(Bone.LEFT_ARM, -8.0f * amount)
				.pitch(Bone.HEAD, 2.0f * amount)
				.pitch(Bone.BODY, 3.0f * amount)
				.pitch(Bone.RIGHT_LEG, 5.0f * amount)
				.pitch(Bone.LEFT_LEG, 5.0f * amount)
				.offset(0.0f, 0.16f * amount, 0.0f)
				.build();
	}

	private static Pose inspectPose(float armPitch, float armRoll, float armYaw,
			float offPitch, float offRoll, float offYaw, float headPitch, float headYaw,
			float bodyYaw, float lift) {
		return Pose.builder()
				.pitch(Bone.RIGHT_ARM, armPitch)
				.roll(Bone.RIGHT_ARM, armRoll)
				.yaw(Bone.RIGHT_ARM, armYaw)
				.pitch(Bone.LEFT_ARM, offPitch)
				.roll(Bone.LEFT_ARM, offRoll)
				.yaw(Bone.LEFT_ARM, offYaw)
				.pitch(Bone.HEAD, headPitch)
				.yaw(Bone.HEAD, headYaw)
				.yaw(Bone.BODY, bodyYaw)
				.offset(0.0f, lift, 0.0f)
				.build();
	}

	private static AnimationClip inspectSword() {
		return AnimationClip.builder(INSPECT_SWORD, MotionCategory.EQUIPMENT, 2.6f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.38f, inspectPose(-58.0f, 16.0f, 6.0f, -8.0f, -4.0f, 0.0f,
						10.0f, 8.0f, 3.0f, 0.05f), Easing.SINE_IN_OUT)
				.keyframe(0.78f, inspectPose(-60.0f, -18.0f, -6.0f, -10.0f, -2.0f, 0.0f,
						12.0f, -6.0f, 2.0f, 0.05f), Easing.SINE_IN_OUT)
				.keyframe(1.15f, inspectPose(-58.0f, 10.0f, 4.0f, -54.0f, -14.0f, 10.0f,
						14.0f, 6.0f, 3.0f, 0.04f), Easing.SINE_IN_OUT)
				.keyframe(1.48f, inspectPose(-56.0f, 6.0f, 2.0f, -48.0f, -10.0f, 8.0f,
						12.0f, 4.0f, 3.0f, 0.04f), Easing.SINE_IN_OUT)
				.keyframe(1.82f, inspectPose(-58.0f, 14.0f, 6.0f, -14.0f, -4.0f, 0.0f,
						10.0f, 8.0f, 3.0f, 0.05f), Easing.SINE_IN_OUT)
				.keyframe(2.15f, inspectPose(-40.0f, 8.0f, 2.0f, -4.0f, 0.0f, 0.0f,
						4.0f, 2.0f, 1.0f, 0.02f), Easing.SINE_IN_OUT)
				.keyframe(2.6f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip inspectPickaxe() {
		return AnimationClip.builder(INSPECT_PICKAXE, MotionCategory.EQUIPMENT, 2.7f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.42f, inspectPose(-60.0f, -14.0f, 8.0f, -6.0f, -2.0f, 0.0f,
						12.0f, 10.0f, 3.0f, 0.06f), Easing.SINE_IN_OUT)
				.keyframe(0.82f, inspectPose(-62.0f, 20.0f, -6.0f, -8.0f, 0.0f, 0.0f,
						14.0f, -8.0f, 2.0f, 0.06f), Easing.SINE_IN_OUT)
				.keyframe(1.18f, inspectPose(-58.0f, 4.0f, 2.0f, -58.0f, -16.0f, 12.0f,
						16.0f, 4.0f, 3.0f, 0.05f), Easing.SINE_IN_OUT)
				.keyframe(1.45f, inspectPose(-56.0f, 0.0f, 0.0f, -50.0f, -12.0f, 8.0f,
						13.0f, 2.0f, 3.0f, 0.09f), Easing.SINE_IN_OUT)
				.keyframe(1.85f, inspectPose(-58.0f, 12.0f, 6.0f, -12.0f, -2.0f, 0.0f,
						11.0f, 8.0f, 3.0f, 0.06f), Easing.SINE_IN_OUT)
				.keyframe(2.25f, inspectPose(-36.0f, 6.0f, 2.0f, -4.0f, 0.0f, 0.0f,
						4.0f, 2.0f, 1.0f, 0.02f), Easing.SINE_IN_OUT)
				.keyframe(2.7f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip inspectSpear() {
		return AnimationClip.builder(INSPECT_SPEAR, MotionCategory.EQUIPMENT, 2.8f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.40f, inspectPose(-66.0f, 8.0f, -10.0f, -20.0f, -6.0f, 6.0f,
						12.0f, 14.0f, 4.0f, 0.05f), Easing.SINE_IN_OUT)
				.keyframe(0.82f, inspectPose(-68.0f, 6.0f, 10.0f, -30.0f, -8.0f, 10.0f,
						10.0f, -12.0f, 3.0f, 0.05f), Easing.SINE_IN_OUT)
				.keyframe(1.22f, inspectPose(-64.0f, 4.0f, -6.0f, -52.0f, -12.0f, 16.0f,
						13.0f, 10.0f, 4.0f, 0.04f), Easing.SINE_IN_OUT)
				.keyframe(1.62f, inspectPose(-62.0f, 2.0f, 4.0f, -44.0f, -10.0f, 12.0f,
						11.0f, -6.0f, 3.0f, 0.04f), Easing.SINE_IN_OUT)
				.keyframe(2.05f, inspectPose(-60.0f, 6.0f, 0.0f, -16.0f, -4.0f, 2.0f,
						9.0f, 6.0f, 2.0f, 0.03f), Easing.SINE_IN_OUT)
				.keyframe(2.35f, inspectPose(-38.0f, 4.0f, 0.0f, -4.0f, 0.0f, 0.0f,
						4.0f, 2.0f, 1.0f, 0.02f), Easing.SINE_IN_OUT)
				.keyframe(2.8f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip inspectMace() {
		return AnimationClip.builder(INSPECT_MACE, MotionCategory.EQUIPMENT, 2.7f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.44f, inspectPose(-58.0f, 20.0f, 4.0f, -30.0f, -8.0f, 6.0f,
						12.0f, 8.0f, 3.0f, 0.10f), Easing.SINE_IN_OUT)
				.keyframe(0.86f, inspectPose(-60.0f, -16.0f, -4.0f, -34.0f, -6.0f, 4.0f,
						14.0f, -8.0f, 2.0f, 0.08f), Easing.SINE_IN_OUT)
				.keyframe(1.24f, inspectPose(-56.0f, 12.0f, 2.0f, -56.0f, -14.0f, 10.0f,
						15.0f, 6.0f, 3.0f, 0.06f), Easing.SINE_IN_OUT)
				.keyframe(1.62f, inspectPose(-54.0f, 4.0f, 0.0f, -48.0f, -10.0f, 8.0f,
						12.0f, 2.0f, 3.0f, 0.11f), Easing.SINE_IN_OUT)
				.keyframe(2.02f, inspectPose(-58.0f, 10.0f, 4.0f, -12.0f, -2.0f, 0.0f,
						10.0f, 6.0f, 2.0f, 0.05f), Easing.SINE_IN_OUT)
				.keyframe(2.35f, inspectPose(-34.0f, 4.0f, 0.0f, -4.0f, 0.0f, 0.0f,
						4.0f, 2.0f, 1.0f, 0.02f), Easing.SINE_IN_OUT)
				.keyframe(2.7f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip toolStance(String id, float rightPitch, float rightRoll,
			float leftPitch, float leftRoll, float bodyYaw, float bodyPitch, float headPitch,
			float headYaw) {
		return stance(id, phase -> {
			double sway = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.RIGHT_ARM, rightPitch + 0.35f * (float) breath)
					.roll(Bone.RIGHT_ARM, rightRoll + 0.30f * (float) sway)
					.pitch(Bone.LEFT_ARM, leftPitch - 0.35f * (float) breath)
					.roll(Bone.LEFT_ARM, leftRoll - 0.30f * (float) sway)
					.yaw(Bone.BODY, bodyYaw)
					.pitch(Bone.BODY, bodyPitch + 0.20f * (float) breath)
					.pitch(Bone.HEAD, headPitch - 0.25f * (float) breath)
					.yaw(Bone.HEAD, headYaw + 0.50f * (float) sway)
					.offset(0.0f, 0.012f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip toolSword() {
		return toolStance(TOOL_SWORD, -7.0f, 3.5f, -2.0f, -2.0f, 1.5f, 0.4f, 0.8f, -1.2f);
	}

	private static AnimationClip toolAxe() {
		return toolStance(TOOL_AXE, -6.0f, 4.0f, -2.0f, -2.0f, 1.2f, 0.5f, 1.0f, -0.8f);
	}

	private static AnimationClip toolPickaxe() {
		return toolStance(TOOL_PICKAXE, -8.0f, 2.5f, -2.0f, -2.0f, 0.8f, 0.6f, 1.2f, -0.8f);
	}

	private static AnimationClip toolShovel() {
		return toolStance(TOOL_SHOVEL, -5.0f, 2.5f, -1.5f, -1.5f, 0.8f, 0.7f, 1.5f, -0.4f);
	}

	private static AnimationClip toolHoe() {
		return toolStance(TOOL_HOE, -5.5f, 3.0f, -1.5f, -1.5f, 0.8f, 0.6f, 1.2f, -0.4f);
	}

	private static AnimationClip toolMace() {
		return toolStance(TOOL_MACE, -5.0f, 5.0f, -1.5f, -1.5f, 1.5f, 0.6f, 0.8f, -1.2f);
	}

	private static AnimationClip maceReady() {
		return stance(MACE_READY, phase -> {
			double breath = Math.sin(phase);
			double sway = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.RIGHT_ARM, -118.0f + 2.5f * (float) breath)
					.roll(Bone.RIGHT_ARM, 12.0f + 1.5f * (float) sway)
					.yaw(Bone.RIGHT_ARM, 4.0f)
					.pitch(Bone.LEFT_ARM, -92.0f - 2.0f * (float) breath)
					.roll(Bone.LEFT_ARM, -14.0f - 1.5f * (float) sway)
					.pitch(Bone.BODY, -6.0f + 0.6f * (float) breath)
					.pitch(Bone.HEAD, 5.0f - 0.6f * (float) breath)
					.pitch(Bone.RIGHT_LEG, -12.0f + 0.8f * (float) sway)
					.pitch(Bone.LEFT_LEG, -12.0f - 0.8f * (float) sway)
					.offset(0.0f, -0.08f + 0.03f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip toolBow() {
		return toolStance(TOOL_BOW, -1.5f, 1.5f, -1.5f, -1.5f, 1.0f, 0.3f, 0.6f, -0.8f);
	}

	private static AnimationClip toolCrossbow() {
		return toolStance(TOOL_CROSSBOW, -2.0f, 1.5f, -1.5f, -1.5f, 0.8f, 0.4f, 0.8f, -0.4f);
	}

	private static AnimationClip toolTrident() {
		return toolStance(TOOL_TRIDENT, -7.0f, 3.5f, -1.5f, -1.5f, 1.5f, 0.4f, 0.6f, -1.2f);
	}

	private static AnimationClip toolSpear() {
		return toolStance(TOOL_SPEAR, -6.0f, 2.5f, -1.5f, -1.5f, 1.2f, 0.4f, 0.8f, -0.8f);
	}

	private static AnimationClip toolShield() {
		return toolStance(TOOL_SHIELD, -1.0f, 1.0f, -3.0f, -2.5f, 1.2f, 0.5f, 0.6f, -1.2f);
	}

	private static AnimationClip toolSpyglass() {
		return toolStance(TOOL_SPYGLASS, -8.0f, 2.5f, -0.8f, -1.0f, 0.4f, 0.4f, 1.2f, -0.4f);
	}

	private static AnimationClip toolBrush() {
		return toolStance(TOOL_BRUSH, -6.0f, 2.5f, -1.0f, -1.5f, 0.8f, 0.6f, 1.5f, -0.4f);
	}

	private static AnimationClip toolFishingRod() {
		return toolStance(TOOL_FISHING_ROD, -8.0f, 2.5f, -1.0f, -1.5f, 0.8f, 0.4f, 0.8f, -0.4f);
	}

	private static AnimationClip toolHorn() {
		return toolStance(TOOL_HORN, -9.0f, 2.5f, -1.0f, -1.5f, 0.4f, -0.2f, -1.2f, -0.4f);
	}

	private static AnimationClip toolTorch() {
		return toolStance(TOOL_TORCH, -7.0f, 2.5f, -1.0f, -1.0f, 0.4f, 0.0f, -0.4f, -0.4f);
	}

	private static AnimationClip toolMap() {
		return toolStance(TOOL_MAP, -5.0f, 2.5f, -5.0f, -2.5f, 0.4f, 1.0f, 2.5f, 0.4f);
	}

	private static AnimationClip toolCompass() {
		return toolStance(TOOL_COMPASS, -5.0f, 2.0f, -1.0f, -1.5f, 0.4f, 0.7f, 1.5f, 0.0f);
	}

	private static AnimationClip toolClock() {
		return toolStance(TOOL_CLOCK, -5.0f, 2.0f, -1.0f, -1.5f, 0.4f, 0.7f, 1.5f, 0.0f);
	}

	private static AnimationClip toolShears() {
		return toolStance(TOOL_SHEARS, -5.0f, 2.5f, -1.0f, -1.5f, 0.8f, 0.5f, 0.8f, -0.4f);
	}

	private static AnimationClip toolFlintAndSteel() {
		return toolStance(TOOL_FLINT_AND_STEEL, -5.0f, 2.5f, -1.0f, -1.5f, 0.8f, 0.5f, 0.8f, -0.4f);
	}

	private static AnimationClip ambientLook() {
		return ambient(AMBIENT_LOOK, 3.5f, phase -> {
			double look = Math.sin(phase);
			double tilt = Math.sin(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.HEAD, 24.0f * (float) look)
					.pitch(Bone.HEAD, -2.0f + 2.0f * (float) tilt)
					.roll(Bone.HEAD, -2.0f * (float) look)
					.yaw(Bone.BODY, 3.0f * (float) look)
					.roll(Bone.BODY, 1.0f * (float) tilt)
					.build();
		});
	}

	private static AnimationClip ambientStretch() {
		return ambient(AMBIENT_STRETCH, 3.0f, phase -> {
			double reach = Math.sin(phase);
			double hold = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.RIGHT_ARM, -34.0f - 8.0f * (float) reach)
					.roll(Bone.RIGHT_ARM, 18.0f + 4.0f * (float) hold)
					.pitch(Bone.LEFT_ARM, -34.0f - 8.0f * (float) reach)
					.roll(Bone.LEFT_ARM, -18.0f - 4.0f * (float) hold)
					.pitch(Bone.BODY, -2.5f - 1.0f * (float) reach)
					.pitch(Bone.HEAD, -6.0f - 2.0f * (float) reach)
					.offset(0.0f, -0.10f * (float) reach, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientYawn() {
		return ambient(AMBIENT_YAWN, 2.6f, phase -> {
			double yawn = Math.sin(phase);
			double settle = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.RIGHT_ARM, -26.0f - 6.0f * (float) yawn)
					.roll(Bone.RIGHT_ARM, 14.0f)
					.pitch(Bone.LEFT_ARM, -3.0f)
					.pitch(Bone.HEAD, -8.0f - 4.0f * (float) yawn)
					.yaw(Bone.HEAD, 3.0f * (float) settle)
					.pitch(Bone.BODY, -1.5f - 0.6f * (float) yawn)
					.offset(0.0f, -0.06f * (float) yawn, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientWeightShift() {
		return ambient(AMBIENT_WEIGHT_SHIFT, 3.2f, phase -> {
			double shift = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.roll(Bone.BODY, 4.0f * (float) shift)
					.yaw(Bone.BODY, 2.0f * (float) Math.sin(phase + 0.5))
					.roll(Bone.HEAD, -2.0f * (float) shift)
					.yaw(Bone.HEAD, 5.0f * (float) Math.sin(phase + 0.8))
					.pitch(Bone.RIGHT_ARM, -2.0f + 1.0f * (float) breath)
					.pitch(Bone.LEFT_ARM, -2.0f + 1.0f * (float) breath)
					.offset(0.18f * (float) shift, 0.03f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientCheckHands() {
		return ambient(AMBIENT_CHECK_HANDS, 2.8f, phase -> {
			double inspect = Math.sin(phase);
			double turn = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.HEAD, 8.0f + 2.0f * (float) inspect)
					.yaw(Bone.HEAD, 6.0f * (float) turn)
					.pitch(Bone.RIGHT_ARM, -18.0f - 3.0f * (float) inspect)
					.roll(Bone.RIGHT_ARM, 8.0f)
					.pitch(Bone.LEFT_ARM, -18.0f + 3.0f * (float) inspect)
					.roll(Bone.LEFT_ARM, -8.0f)
					.pitch(Bone.BODY, 1.5f)
					.build();
		});
	}

	private static AnimationClip ambientTapFoot() {
		return ambient(AMBIENT_TAP_FOOT, 2.2f, phase -> {
			double tap = Math.sin(phase * 2.0);
			double shift = Math.sin(phase);
			return Pose.builder()
					.pitch(Bone.RIGHT_LEG, -6.0f + 4.0f * (float) tap)
					.pitch(Bone.LEFT_LEG, 2.0f)
					.roll(Bone.BODY, 1.5f * (float) shift)
					.yaw(Bone.HEAD, 4.0f * (float) shift)
					.pitch(Bone.HEAD, 1.0f)
					.pitch(Bone.RIGHT_ARM, -2.0f)
					.pitch(Bone.LEFT_ARM, -2.0f)
					.offset(0.0f, 0.02f * (float) Math.abs(tap), 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientRollShoulders() {
		return ambient(AMBIENT_ROLL_SHOULDERS, 2.6f, phase -> {
			double roll = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.roll(Bone.RIGHT_ARM, 10.0f + 4.0f * (float) roll)
					.roll(Bone.LEFT_ARM, -10.0f - 4.0f * (float) roll)
					.pitch(Bone.RIGHT_ARM, -4.0f + 1.0f * (float) breath)
					.pitch(Bone.LEFT_ARM, -4.0f + 1.0f * (float) breath)
					.roll(Bone.BODY, 1.5f * (float) roll)
					.yaw(Bone.BODY, 2.0f * (float) breath)
					.pitch(Bone.HEAD, -1.0f)
					.yaw(Bone.HEAD, 3.0f * (float) roll)
					.build();
		});
	}

	private static AnimationClip ambientCrackNeck() {
		return ambient(AMBIENT_CRACK_NECK, 2.2f, phase -> {
			double tilt = Math.sin(phase);
			double counter = Math.sin(phase * 2.0);
			return Pose.builder()
					.roll(Bone.HEAD, 12.0f * (float) tilt)
					.yaw(Bone.HEAD, 4.0f * (float) counter)
					.roll(Bone.BODY, -2.0f * (float) tilt)
					.roll(Bone.RIGHT_ARM, 2.0f * (float) tilt)
					.roll(Bone.LEFT_ARM, -2.0f * (float) tilt)
					.build();
		});
	}

	private static AnimationClip ambientSigh() {
		return ambient(AMBIENT_SIGH, 2.6f, phase -> {
			double sigh = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 2.5f + 1.0f * (float) sigh)
					.pitch(Bone.HEAD, 4.0f + 2.0f * (float) sigh)
					.pitch(Bone.RIGHT_ARM, 2.0f - 1.0f * (float) breath)
					.pitch(Bone.LEFT_ARM, 2.0f - 1.0f * (float) breath)
					.roll(Bone.RIGHT_ARM, 3.0f)
					.roll(Bone.LEFT_ARM, -3.0f)
					.offset(0.0f, 0.08f * (float) sigh, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientLookMoon() {
		return ambient(AMBIENT_LOOK_MOON, 3.8f, phase -> {
			double look = Math.sin(phase);
			double drift = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.HEAD, -10.0f - 3.0f * (float) look)
					.yaw(Bone.HEAD, 8.0f * (float) drift)
					.roll(Bone.HEAD, -2.0f * (float) look)
					.pitch(Bone.BODY, -1.5f - 0.5f * (float) look)
					.yaw(Bone.BODY, 2.0f * (float) drift)
					.pitch(Bone.RIGHT_ARM, -3.0f)
					.pitch(Bone.LEFT_ARM, -3.0f)
					.build();
		});
	}

	private static AnimationClip ambientShiver() {
		return ambient(AMBIENT_SHIVER, 1.6f, phase -> {
			double shake = Math.sin(phase * 3.0);
			double fast = Math.sin(phase * 2.0 + 0.7);
			return Pose.builder()
					.roll(Bone.BODY, 1.8f * (float) shake)
					.yaw(Bone.BODY, 1.2f * (float) fast)
					.pitch(Bone.HEAD, 2.0f + 1.0f * (float) fast)
					.roll(Bone.HEAD, -1.2f * (float) shake)
					.roll(Bone.RIGHT_ARM, 3.0f + 2.0f * (float) shake)
					.roll(Bone.LEFT_ARM, -3.0f - 2.0f * (float) shake)
					.pitch(Bone.RIGHT_ARM, 2.0f + 1.0f * (float) fast)
					.pitch(Bone.LEFT_ARM, 2.0f - 1.0f * (float) fast)
					.offset(0.04f * (float) shake, 0.02f * (float) fast, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientWetShake() {
		return ambient(AMBIENT_WET_SHAKE, 1.2f, phase -> {
			double shake = Math.sin(phase * 3.0);
			double open = Math.sin(phase * 2.0);
			return Pose.builder()
					.yaw(Bone.BODY, 6.0f * (float) shake)
					.roll(Bone.BODY, 3.0f * (float) open)
					.yaw(Bone.HEAD, -5.0f * (float) shake)
					.roll(Bone.HEAD, -2.0f * (float) open)
					.roll(Bone.RIGHT_ARM, 18.0f + 5.0f * (float) shake)
					.roll(Bone.LEFT_ARM, -18.0f - 5.0f * (float) shake)
					.pitch(Bone.RIGHT_ARM, -2.0f + 3.0f * (float) open)
					.pitch(Bone.LEFT_ARM, -2.0f - 3.0f * (float) open)
					.offset(0.05f * (float) shake, 0.0f, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientPanicFire() {
		return ambient(AMBIENT_PANIC_FIRE, 1.0f, phase -> {
			double flail = Math.sin(phase * 3.0);
			double fast = Math.sin(phase * 2.0 + 0.5);
			return Pose.builder()
					.roll(Bone.RIGHT_ARM, 34.0f + 10.0f * (float) flail)
					.roll(Bone.LEFT_ARM, -34.0f - 10.0f * (float) flail)
					.pitch(Bone.RIGHT_ARM, -6.0f + 8.0f * (float) fast)
					.pitch(Bone.LEFT_ARM, -6.0f - 8.0f * (float) fast)
					.roll(Bone.BODY, 3.0f * (float) flail)
					.yaw(Bone.BODY, 2.0f * (float) fast)
					.pitch(Bone.HEAD, 2.0f + 2.0f * (float) fast)
					.roll(Bone.HEAD, -2.0f * (float) flail)
					.pitch(Bone.RIGHT_LEG, 4.0f * (float) fast)
					.pitch(Bone.LEFT_LEG, -4.0f * (float) fast)
					.offset(0.08f * (float) flail, 0.02f * (float) fast, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientGasp() {
		return ambient(AMBIENT_GASP, 1.4f, phase -> {
			double gasp = Math.sin(phase);
			double fast = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 5.0f + 1.5f * (float) gasp)
					.pitch(Bone.HEAD, -6.0f - 2.0f * (float) gasp)
					.yaw(Bone.HEAD, 2.0f * (float) fast)
					.roll(Bone.RIGHT_ARM, 12.0f + 3.0f * (float) gasp)
					.roll(Bone.LEFT_ARM, -12.0f - 3.0f * (float) gasp)
					.pitch(Bone.RIGHT_ARM, -6.0f + 2.0f * (float) fast)
					.pitch(Bone.LEFT_ARM, -6.0f - 2.0f * (float) fast)
					.offset(0.0f, 0.10f * (float) gasp, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientSleep() {
		return ambient(AMBIENT_SLEEP, 6.0f, phase -> {
			double breath = Math.sin(phase);
			double drift = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 0.8f + 0.5f * (float) breath)
					.pitch(Bone.HEAD, -0.5f - 0.3f * (float) breath)
					.yaw(Bone.HEAD, 1.0f * (float) drift)
					.pitch(Bone.RIGHT_ARM, -1.0f + 0.4f * (float) breath)
					.pitch(Bone.LEFT_ARM, -1.0f + 0.4f * (float) breath)
					.offset(0.0f, -0.05f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientRain() {
		return ambient(AMBIENT_RAIN, 2.8f, phase -> {
			double reach = Math.sin(phase);
			double shiver = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 4.0f + 0.6f * (float) shiver)
					.pitch(Bone.HEAD, 5.0f - 1.0f * (float) reach)
					.pitch(Bone.RIGHT_ARM, -30.0f - 4.0f * (float) reach)
					.roll(Bone.RIGHT_ARM, 26.0f)
					.pitch(Bone.LEFT_ARM, -8.0f)
					.roll(Bone.LEFT_ARM, -12.0f)
					.offset(0.0f, 0.04f * (float) shiver, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientHeat() {
		return ambient(AMBIENT_HEAT, 3.0f, phase -> {
			double fan = Math.sin(phase * 2.0);
			double wipe = Math.sin(phase);
			return Pose.builder()
					.pitch(Bone.BODY, 2.0f + 0.4f * (float) wipe)
					.pitch(Bone.HEAD, -3.0f - 1.5f * (float) wipe)
					.pitch(Bone.RIGHT_ARM, -34.0f - 6.0f * (float) wipe)
					.roll(Bone.RIGHT_ARM, 22.0f + 14.0f * (float) fan)
					.pitch(Bone.LEFT_ARM, -4.0f)
					.roll(Bone.LEFT_ARM, -6.0f)
					.offset(0.0f, 0.02f * (float) fan, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientLowHealth() {
		return ambient(AMBIENT_LOW_HEALTH, 2.8f, phase -> {
			double breath = Math.sin(phase * 2.0);
			double brace = Math.sin(phase);
			return Pose.builder()
					.pitch(Bone.BODY, 6.0f + 1.2f * (float) breath)
					.pitch(Bone.HEAD, 7.0f + 1.0f * (float) breath)
					.pitch(Bone.RIGHT_ARM, -26.0f - 3.0f * (float) brace)
					.roll(Bone.RIGHT_ARM, 24.0f)
					.pitch(Bone.LEFT_ARM, -6.0f)
					.roll(Bone.LEFT_ARM, -8.0f)
					.offset(0.0f, 0.06f + 0.04f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip ambientHungry() {
		return ambient(AMBIENT_HUNGRY, 2.4f, phase -> {
			double press = Math.sin(phase);
			double breath = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 6.0f + 0.8f * (float) breath)
					.pitch(Bone.HEAD, 6.0f - 1.0f * (float) press)

					.pitch(Bone.RIGHT_ARM, -58.0f - 4.0f * (float) press)
					.yaw(Bone.RIGHT_ARM, -14.0f)
					.roll(Bone.RIGHT_ARM, 10.0f)
					.pitch(Bone.LEFT_ARM, -6.0f)
					.offset(0.0f, 0.03f * (float) breath, 0.0f)
					.build();
		});
	}

	private static AnimationClip hungerPang() {
		return AnimationClip.builder(HUNGER_PANG, MotionCategory.ENVIRONMENT, 1.30f, false)
				.keyframe(0.0f, Pose.ZERO, Easing.SINE_IN_OUT)
				.keyframe(0.16f, Pose.builder()
						.pitch(Bone.BODY, 7.0f)
						.pitch(Bone.HEAD, 7.0f)
						.pitch(Bone.RIGHT_ARM, -52.0f)
						.yaw(Bone.RIGHT_ARM, -12.0f)
						.roll(Bone.RIGHT_ARM, 8.0f)
						.pitch(Bone.LEFT_ARM, -6.0f)
						.offset(0.0f, 0.08f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.42f, Pose.builder()
						.pitch(Bone.BODY, 13.0f)
						.pitch(Bone.HEAD, 12.0f)

						.pitch(Bone.RIGHT_ARM, -64.0f)
						.yaw(Bone.RIGHT_ARM, -16.0f)
						.roll(Bone.RIGHT_ARM, 10.0f)
						.pitch(Bone.LEFT_ARM, -9.0f)
						.yaw(Bone.LEFT_ARM, 4.0f)
						.pitch(Bone.RIGHT_LEG, 2.0f)
						.pitch(Bone.LEFT_LEG, -2.0f)
						.offset(0.0f, 0.20f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(0.78f, Pose.builder()
						.pitch(Bone.BODY, 7.0f)
						.pitch(Bone.HEAD, 6.0f)
						.pitch(Bone.RIGHT_ARM, -44.0f)
						.yaw(Bone.RIGHT_ARM, -9.0f)
						.roll(Bone.RIGHT_ARM, 6.0f)
						.offset(0.0f, 0.06f, 0.0f)
						.build(), Easing.SINE_IN_OUT)
				.keyframe(1.30f, Pose.ZERO, Easing.SINE_IN_OUT)
				.build();
	}

	private static AnimationClip statusNausea() {
		return status(STATUS_NAUSEA, 4.0f, phase -> {
			double sway = Math.sin(phase);
			double wobble = Math.sin(phase * 2.0);
			return Pose.builder()
					.pitch(Bone.BODY, 3.5f + 1.5f * (float) wobble)
					.roll(Bone.BODY, 7.0f * (float) sway)

					.pitch(Bone.HEAD, 9.0f + 2.5f * (float) Math.sin(phase + 0.5))
					.roll(Bone.HEAD, -10.0f * (float) sway)
					.yaw(Bone.HEAD, 9.0f * (float) Math.cos(phase + 0.3))
					.pitch(Bone.RIGHT_ARM, -14.0f + 3.0f * (float) sway)
					.roll(Bone.RIGHT_ARM, 18.0f + 4.0f * (float) sway)
					.pitch(Bone.LEFT_ARM, -12.0f - 3.0f * (float) sway)
					.roll(Bone.LEFT_ARM, -20.0f - 4.0f * (float) sway)
					.pitch(Bone.RIGHT_LEG, -2.0f + 2.0f * (float) sway)
					.pitch(Bone.LEFT_LEG, 2.0f - 2.0f * (float) sway)
					.offset(0.22f * (float) sway, 0.08f + 0.04f * (float) wobble, 0.0f)
					.build();
		});
	}

	private static AnimationClip statusPoison() {
		return status(STATUS_POISON, 3.0f, phase -> {
			double wave = Math.sin(phase * 2.0);

			double shiver = Math.sin(phase * 3.0);
			return Pose.builder()
					.pitch(Bone.BODY, 12.0f + 1.4f * (float) wave)
					.roll(Bone.BODY, 1.4f * (float) shiver)
					.pitch(Bone.HEAD, 14.0f + 2.0f * (float) wave)
					.yaw(Bone.HEAD, 3.0f * (float) shiver)
					.roll(Bone.HEAD, 2.0f * (float) shiver)

					.pitch(Bone.RIGHT_ARM, -62.0f - 4.0f * (float) wave)
					.yaw(Bone.RIGHT_ARM, -15.0f)
					.roll(Bone.RIGHT_ARM, 10.0f)
					.pitch(Bone.LEFT_ARM, -18.0f)
					.yaw(Bone.LEFT_ARM, 6.0f)
					.roll(Bone.LEFT_ARM, -6.0f)
					.pitch(Bone.RIGHT_LEG, 2.0f)
					.pitch(Bone.LEFT_LEG, 2.0f)
					.offset(0.0f, 0.09f + 0.03f * (float) wave, 0.0f)
					.build();
		});
	}

	private static AnimationClip statusWeak() {
		return status(STATUS_WEAK, 3.5f, phase -> {
			double breath = Math.sin(phase * 2.0);
			double sway = Math.sin(phase);
			return Pose.builder()
					.pitch(Bone.BODY, 11.0f + 1.0f * (float) breath)
					.roll(Bone.BODY, 2.0f * (float) sway)
					.pitch(Bone.HEAD, 13.0f + 1.2f * (float) breath)
					.yaw(Bone.HEAD, 3.0f * (float) sway)

					.pitch(Bone.RIGHT_ARM, -12.0f + 1.5f * (float) breath)
					.yaw(Bone.RIGHT_ARM, -6.0f)
					.roll(Bone.RIGHT_ARM, 4.0f)
					.pitch(Bone.LEFT_ARM, -12.0f + 1.5f * (float) breath)
					.yaw(Bone.LEFT_ARM, 6.0f)
					.roll(Bone.LEFT_ARM, -4.0f)
					.pitch(Bone.RIGHT_LEG, -1.0f)
					.pitch(Bone.LEFT_LEG, -1.0f)
					.offset(0.0f, 0.10f + 0.02f * (float) breath, 0.0f)
					.build();
		});
	}
}
