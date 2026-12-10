package com.motioncraft.engine;

import java.util.Map;
import java.util.Objects;

public final class MotionEngine {
	private static final float MAX_ROTATION_DEGREES = 75.0f;
	private static final float MAX_ARM_ROTATION_DEGREES = 180.0f;
	private static final double MAX_DELTA_SECONDS = 0.1;
	private static final float FADE_IN_SECONDS = 0.06f;
	private static final float FADE_OUT_SECONDS = 0.10f;
	private static final float TURN_SMOOTHING_SECONDS = 0.12f;
	private static final float TURN_SCALE = 0.03f;
	private static final float TURN_LIMIT = 5.0f;
	private static final float TWIST_SCALE = 0.06f;
	private static final float TWIST_LIMIT = 12.0f;
	private static final float STEP_FREQUENCY = 9.0f;
	private static final double TWO_PI = Math.PI * 2.0;
	private static final double WALK_PHASE_SCALE = 0.6662;
	private static final float GAIT_SCALE = 2.0f;

	private static final float WATER_TRANSITION_SECONDS = 0.45f;
	private static final float WATER_SHAKE_DECAY_SECONDS = 0.35f;
	private static final float WATER_SHAKE_FREQUENCY = 18.0f;
	private static final float PEAK_SPEED_DECAY = 0.06f;
	private static final float BRAKE_PEAK_SPEED = 0.24f;
	private static final float BRAKE_STOP_SPEED = 0.035f;

	private static final float ELYTRA_SMOOTHING_SECONDS = 0.18f;
	private static final float ELYTRA_LEAN_SCALE = 0.05f;
	private static final float ELYTRA_LEAN_LIMIT = 22.0f;
	private static final float ELYTRA_PITCH_SCALE = 55.0f;
	private static final float ELYTRA_PITCH_LIMIT = 18.0f;
	private static final float ELYTRA_SWEEP_SCALE = 30.0f;
	private static final float ELYTRA_SWEEP_LIMIT = 14.0f;

	private static final float CLIMB_LOOK_SCALE = 60.0f;
	private static final float CLIMB_LOOK_LIMIT = 8.0f;

	private static final float ACTION_FADE_IN_SECONDS = 0.10f;
	private static final float ACTION_FADE_OUT_SECONDS = 0.15f;
	private static final float EQUIPMENT_FADE_SECONDS = 0.20f;
	private static final float AMBIENT_FADE_IN_SECONDS = 0.20f;
	private static final float AMBIENT_FADE_OUT_SECONDS = 0.30f;
	private static final float AMBIENT_INITIAL_COOLDOWN = 2.0f;
	private static final float ENVIRONMENT_COOLDOWN_SECONDS = 4.0f;

	private static final float INSPECT_FADE_IN_SECONDS = 0.25f;
	private static final float INSPECT_FADE_OUT_SECONDS = 0.35f;
	private static final float INSPECT_FIRST_COOLDOWN_SECONDS = 3.0f;
	private static final float INSPECT_COOLDOWN_SECONDS = 9.0f;
	private static final float INSPECT_STILL_SECONDS = 1.5f;
	private static final float INSPECT_EQUIPMENT_SUPPRESSION = 0.85f;

	private static final float REACTION_FADE_IN_SECONDS = 0.04f;
	private static final float REACTION_FADE_OUT_SECONDS = 0.16f;

	private static final float STATUS_FADE_IN_SECONDS = 0.35f;
	private static final float STATUS_FADE_OUT_SECONDS = 0.45f;

	private static final float NEED_INITIAL_COOLDOWN = 4.0f;
	private static final float NEED_MIN_COOLDOWN = 10.0f;
	private static final float NEED_RANDOM_COOLDOWN = 6.0f;
	private static final float NEED_MIN_RETRY_SECONDS = 2.0f;

	private static final float MACE_DIVE_FALL_DISTANCE = 1.5f;
	private static final float MACE_DIVE_VERTICAL_VELOCITY = -0.25f;
	private static final float MACE_LAND_FALL_DISTANCE = 2.0f;
	private static final float MAX_VARIATION = 0.10f;
	private static final float WEATHER_HUNCH_SECONDS = 0.35f;

	private Map<String, AnimationClip> clips;

	private MotionState previousState;
	private String currentClipId;
	private double currentTime;
	private String previousClipId;
	private double previousTime;
	private double transitionElapsed;
	private double transitionDuration;
	private String oneShotClipId;
	private double oneShotTime;
	private float oneShotImpact = 1.0f;
	private boolean oneShotIsEmote;
	private float turnLean;
	private float turnTwist;
	private float turnStep;
	private float turnActivity;
	private float peakSpeed;
	private float waterShake;
	private float waterShakePhase;
	private float elytraLean;
	private float elytraPitch;
	private float elytraSweep;
	private String actionClipId;
	private double actionTime;
	private float actionWeight;
	private String equipmentClipId;
	private double equipmentTime;
	private float equipmentWeight;
	private String ambientClipId;
	private double ambientTime;
	private float ambientWeight;
	private float ambientCooldown = AMBIENT_INITIAL_COOLDOWN;
	private float environmentCooldown;
	private int ambientCursor;
	private String inspectClipId;
	private double inspectTime;
	private float inspectWeight;
	private float inspectCooldown = INSPECT_FIRST_COOLDOWN_SECONDS;
	private float inspectStill;
	private float inspectVariation;
	private String statusClipId;
	private double statusTime;
	private float statusWeight;
	private float hungerCooldown = NEED_INITIAL_COOLDOWN;
	private String reactionClipId;
	private double reactionTime;
	private float reactionWeight;
	private float oneShotVariation;
	private float actionVariation;
	private int variationState = 12345;
	private float weatherHunch;
	private Pose pose = Pose.ZERO;

	public MotionEngine(Map<String, AnimationClip> clips) {
		this.clips = Map.copyOf(Objects.requireNonNull(clips, "clips"));
	}

	public void reload(Map<String, AnimationClip> clips) {
		this.clips = Map.copyOf(Objects.requireNonNull(clips, "clips"));
		reset();
	}

	public boolean playOnce(String id, MotionSettings settings) {
		Objects.requireNonNull(settings, "settings");
		if (id == null || !clips.containsKey(id)) {
			return false;
		}
		triggerOneShot(id, 1.0f, settings, false);
		return id.equals(oneShotClipId);
	}

	public void update(MotionState state, MotionSettings settings, double deltaSeconds) {
		Objects.requireNonNull(state, "state");
		Objects.requireNonNull(settings, "settings");

		double rawDelta = clamp(deltaSeconds, 0.0, MAX_DELTA_SECONDS);
		if (!settings.enabled()) {
			reset();
			return;
		}

		if (previousState == null) {
			previousState = state;
		}

		updatePeakSpeed(state, rawDelta);
		maybeTriggerEmote(state, settings);
		maybeTriggerOneShot(state, settings);
		maybeTriggerActionOneShot(state, settings);
		maybeTriggerHunger(state, settings, rawDelta);

		boolean waterChanged = previousState.inWater() != state.inWater();
		if (waterChanged) {
			waterShake = waterShakeAmplitude(state, settings);
			waterShakePhase = 0.0f;
		}

		String desired = chooseLocomotion(state, settings);
		if (!Objects.equals(desired, currentClipId)) {
			previousClipId = currentClipId;
			previousTime = currentTime;
			currentClipId = desired;
			currentTime = 0.0;
			transitionElapsed = 0.0;
			float transition = settings.transitionSeconds();
			if (waterChanged) {
				transition = Math.max(transition, WATER_TRANSITION_SECONDS);
			}
			transitionDuration = transition;
		}

		double animationDelta = rawDelta * settings.speed();
		if (currentClipId != null) {
			currentTime = advanceClipTime(clips.get(currentClipId), state, currentTime, animationDelta);
		}
		if (previousClipId != null) {
			previousTime = advanceClipTime(clips.get(previousClipId), state, previousTime, animationDelta);
			transitionElapsed += animationDelta;
			if (transitionElapsed >= transitionDuration) {
				previousClipId = null;
				previousTime = 0.0;
			}
		}

		advanceOneShot(animationDelta);
		updateTurnLean(state, settings, rawDelta);
		updateElytra(state, settings, rawDelta);
		updateWaterShake(rawDelta);
		updateAction(state, settings, animationDelta);

		updateStatus(state, settings, rawDelta, animationDelta);

		updateInspection(state, settings, rawDelta, animationDelta);
		updateEquipment(state, settings, rawDelta);
		updateAmbient(state, settings, rawDelta, animationDelta);
		updateReaction(state, settings, animationDelta);
		updateWeatherHunch(state, settings, rawDelta);

		pose = buildPose(state, settings);
		previousState = state;
	}

	public void reset() {
		previousState = null;
		currentClipId = null;
		currentTime = 0.0;
		previousClipId = null;
		previousTime = 0.0;
		transitionElapsed = 0.0;
		transitionDuration = 0.0;
		oneShotClipId = null;
		oneShotTime = 0.0;
		oneShotImpact = 1.0f;
		oneShotIsEmote = false;
		turnLean = 0.0f;
		turnTwist = 0.0f;
		turnStep = 0.0f;
		turnActivity = 0.0f;
		peakSpeed = 0.0f;
		waterShake = 0.0f;
		waterShakePhase = 0.0f;
		elytraLean = 0.0f;
		elytraPitch = 0.0f;
		elytraSweep = 0.0f;
		actionClipId = null;
		actionTime = 0.0;
		actionWeight = 0.0f;
		equipmentClipId = null;
		equipmentTime = 0.0;
		equipmentWeight = 0.0f;
		ambientClipId = null;
		ambientTime = 0.0;
		ambientWeight = 0.0f;
		ambientCooldown = AMBIENT_INITIAL_COOLDOWN;
		environmentCooldown = 0.0f;
		ambientCursor = 0;
		inspectClipId = null;
		inspectTime = 0.0;
		inspectWeight = 0.0f;
		inspectCooldown = INSPECT_FIRST_COOLDOWN_SECONDS;
		inspectStill = 0.0f;
		inspectVariation = 0.0f;
		statusClipId = null;
		statusTime = 0.0;
		statusWeight = 0.0f;
		hungerCooldown = NEED_INITIAL_COOLDOWN;
		reactionClipId = null;
		reactionTime = 0.0;
		reactionWeight = 0.0f;
		oneShotVariation = 0.0f;
		actionVariation = 0.0f;
		variationState = 12345;
		weatherHunch = 0.0f;
		pose = Pose.ZERO;
	}

	public Pose pose() {
		return pose;
	}

	public String currentClipId() {
		return currentClipId;
	}

	public String oneShotClipId() {
		return oneShotClipId;
	}

	public float turnLean() {
		return turnLean;
	}

	public float turnTwist() {
		return turnTwist;
	}

	public float turnStep() {
		return turnStep;
	}

	public float turnActivity() {
		return turnActivity;
	}

	public float waterShake() {
		return waterShake;
	}

	public float elytraLean() {
		return elytraLean;
	}

	public float elytraPitch() {
		return elytraPitch;
	}

	public float elytraSweep() {
		return elytraSweep;
	}

	public String actionClipId() {
		return actionClipId;
	}

	public String equipmentClipId() {
		return equipmentClipId;
	}

	public String ambientClipId() {
		return ambientClipId;
	}

	public float actionWeight() {
		return actionWeight;
	}

	public float equipmentWeight() {
		return equipmentWeight;
	}

	public float ambientWeight() {
		return ambientWeight;
	}

	public String inspectClipId() {
		return inspectClipId;
	}

	public float inspectWeight() {
		return inspectWeight;
	}

	public String statusClipId() {
		return statusClipId;
	}

	public float statusWeight() {
		return statusWeight;
	}

	public String reactionClipId() {
		return reactionClipId;
	}

	public float reactionWeight() {
		return reactionWeight;
	}

	public float oneShotVariation() {
		return oneShotVariation;
	}

	public float actionVariation() {
		return actionVariation;
	}

	public float weatherHunch() {
		return weatherHunch;
	}

	public boolean emotePlaying() {
		return oneShotIsEmote && oneShotClipId != null;
	}

	public boolean cancelEmote() {
		if (!emotePlaying()) {
			return false;
		}
		oneShotClipId = null;
		oneShotTime = 0.0;
		oneShotImpact = 1.0f;
		oneShotIsEmote = false;
		return true;
	}

	public boolean isTransitioning() {
		return previousClipId != null;
	}

	private String chooseLocomotion(MotionState state, MotionSettings settings) {
		if (state.riding() || state.sleeping()) {
			return null;
		}

		String id;
		if (state.climbing()) {
			id = MotionClips.CLIMB;
		} else if (state.gliding()) {
			id = MotionClips.ELYTRA;
		} else if (state.crawling()) {
			id = MotionClips.CRAWL;
		} else {
			boolean aquatic = state.inWater() && (state.underWater() || state.swimming() || !state.onGround());
			if (aquatic) {
				if (state.underWater()) {
					id = state.moving() ? MotionClips.SWIM_UNDER : MotionClips.FLOAT;
				} else {
					id = state.moving() ? MotionClips.SWIM_SURFACE : MotionClips.FLOAT;
				}
			} else if (!state.onGround()) {
				if (MotionClips.JUMP.equals(oneShotClipId) && state.ascending()) {
					return null;
				}
				id = MotionClips.FALL;
			} else if (state.sneaking()) {
				id = state.moving() ? MotionClips.SNEAK_WALK : MotionClips.SNEAK_IDLE;
			} else if (state.sprinting() && state.moving()) {
				id = MotionClips.RUN;
			} else if (state.moving()) {
				id = MotionClips.WALK;
			} else {
				id = MotionClips.IDLE;
			}
		}

		AnimationClip clip = clips.get(id);
		if (clip == null || !settings.active(clip.configId(), clip.category())) {
			return null;
		}
		return id;
	}

	private void updatePeakSpeed(MotionState state, double rawDelta) {
		if (state.inWater() || state.climbing() || state.crawling() || state.riding() || state.gliding()
				|| state.sleeping()) {
			peakSpeed = 0.0f;
			return;
		}
		if (state.horizontalSpeed() > peakSpeed) {
			peakSpeed = state.horizontalSpeed();
		} else {
			peakSpeed = Math.max(0.0f, peakSpeed - PEAK_SPEED_DECAY * (float) rawDelta);
		}
	}

	private void maybeTriggerOneShot(MotionState state, MotionSettings settings) {
		if (previousState == null || state.riding() || state.gliding() || state.climbing() || state.crawling()
				|| state.sleeping()) {
			return;
		}

		boolean elytraLanding = previousState.gliding() && !state.gliding()
				&& state.onGround() && !state.inWater();
		if (elytraLanding) {
			float impact = clamp(Math.max(previousState.fallDistance() / 3.0f,
					-previousState.verticalVelocity() / 0.9f), 0.45f, 1.0f);
			triggerOneShot(MotionClips.ELYTRA_LAND, impact, settings);
			peakSpeed = 0.0f;
		}

		boolean maceLanding = !elytraLanding && state.onGround() && !previousState.onGround()
				&& !state.inWater() && previousState.tool() == ToolKind.MACE
				&& previousState.fallDistance() >= MACE_LAND_FALL_DISTANCE;
		if (maceLanding) {
			float impact = clamp(Math.max(-previousState.verticalVelocity() / 0.9f,
					previousState.fallDistance() / 4.0f), 0.4f, 1.0f);
			triggerOneShot(MotionClips.MACE_LAND, impact, settings);
			peakSpeed = 0.0f;
		}

		if (!state.onGround() && previousState.onGround() && !state.inWater()
				&& state.verticalVelocity() > 0.15f) {
			triggerOneShot(MotionClips.JUMP, 1.0f, settings);
			peakSpeed = 0.0f;
		}

		if (!elytraLanding && !maceLanding && state.onGround() && !previousState.onGround()
				&& !state.inWater()
				&& (previousState.verticalVelocity() < -0.25f || previousState.fallDistance() > 0.75f)) {
			float impact = clamp(Math.max(-previousState.verticalVelocity() / 0.9f,
					previousState.fallDistance() / 3.0f), 0.35f, 1.0f);
			triggerOneShot(MotionClips.LAND, impact, settings);
			peakSpeed = 0.0f;
		}

		if (previousState.onGround() && state.onGround() && !state.inWater()
				&& !state.sneaking() && oneShotClipId == null
				&& state.horizontalSpeed() < BRAKE_STOP_SPEED
				&& previousState.horizontalSpeed() >= BRAKE_STOP_SPEED
				&& peakSpeed > BRAKE_PEAK_SPEED) {
			float impact = clamp(peakSpeed / 0.3f, 0.4f, 1.0f);
			triggerOneShot(MotionClips.BRAKE, impact, settings);
			peakSpeed = 0.0f;
		}
	}

	private void maybeTriggerEmote(MotionState state, MotionSettings settings) {
		if (previousState == null || state.riding() || state.sleeping()) {
			return;
		}
		Emote emote = state.emote();
		if (emote == Emote.NONE || emote == previousState.emote()) {
			return;
		}
		String clip = switch (emote) {
			case WAVE -> MotionClips.EMOTE_WAVE;
			case CLAP -> MotionClips.EMOTE_CLAP;
			case ANGRY -> MotionClips.EMOTE_ANGRY;
			case CELEBRATE -> MotionClips.EMOTE_CELEBRATE;
			default -> null;
		};
		if (clip != null) {
			triggerEmote(clip, settings);
		}
	}

	private void maybeTriggerActionOneShot(MotionState state, MotionSettings settings) {
		if (previousState == null || state.riding() || state.sleeping() || state.gliding()) {
			return;
		}

		MotionAction action = state.action();
		MotionAction previous = previousState.action();

		if (action == MotionAction.ATTACK || action == MotionAction.ATTACK_CRIT
				|| action == MotionAction.ATTACK_SWEEP || action == MotionAction.MACE_SMASH
				|| action == MotionAction.SPEAR_THRUST) {
			boolean newSwing = previous != action
					|| state.swingProgress() + 0.35f < previousState.swingProgress();
			if (newSwing) {
				String clip = switch (action) {
					case ATTACK_CRIT -> MotionClips.ATTACK_CRIT;
					case ATTACK_SWEEP -> MotionClips.ATTACK_SWEEP;
					case MACE_SMASH -> MotionClips.MACE_SMASH;
					case SPEAR_THRUST -> MotionClips.SPEAR_THRUST;
					default -> MotionClips.ATTACK;
				};
				triggerOneShot(clip, 1.0f, settings);
			}
		} else if (action != previous && action.oneShot()) {
			switch (action) {
				case PLACE -> triggerOneShot(MotionClips.PLACE, 1.0f, settings);
				case INTERACT -> triggerOneShot(MotionClips.INTERACT, 1.0f, settings);
				case OPEN_CONTAINER -> triggerOneShot(MotionClips.CONTAINER_OPEN, 1.0f, settings);
				case THROW -> triggerOneShot(MotionClips.THROW, 1.0f, settings);
				case BUCKET -> triggerOneShot(MotionClips.BUCKET, 1.0f, settings);
				case FIREWORK -> triggerOneShot(MotionClips.FIREWORK, 1.0f, settings);
				case LEASH -> triggerOneShot(MotionClips.LEASH, 1.0f, settings);
				case FISHING_CAST -> triggerOneShot(MotionClips.FISHING_CAST, 1.0f, settings);
				case CROSSBOW_SHOOT -> triggerOneShot(MotionClips.CROSSBOW_SHOOT, 1.0f, settings);
				case TRIDENT_THROW -> triggerOneShot(MotionClips.TRIDENT_THROW, 1.0f, settings);
				default -> {
				}
			}
		}

		if (previous == MotionAction.CROSSBOW_CHARGE && action != MotionAction.CROSSBOW_CHARGE) {
			triggerOneShot(MotionClips.CROSSBOW_SHOOT, 1.0f, settings);
		}
		if (previous == MotionAction.TRIDENT_CHARGE && action != MotionAction.TRIDENT_CHARGE) {
			triggerOneShot(MotionClips.TRIDENT_THROW, 1.0f, settings);
		}
		if (action == MotionAction.BOW && previous != MotionAction.BOW) {
			triggerOneShot(MotionClips.BOW_DRAW, 1.0f, settings);
		}
		if (previous == MotionAction.BOW && action != MotionAction.BOW) {
			triggerOneShot(MotionClips.BOW_SHOOT, 1.0f, settings);
		}
	}

	private void maybeTriggerHunger(MotionState state, MotionSettings settings, double rawDelta) {
		hungerCooldown = Math.max(0.0f, hungerCooldown - (float) rawDelta);
		if (hungerCooldown > 0.0f) {
			return;
		}
		boolean hungryWalking = state.onGround() && state.moving() && !state.sprinting()
				&& !state.inWater() && !state.sneaking() && !state.riding() && !state.sleeping()
				&& !state.gliding() && !state.climbing() && !state.crawling()
				&& state.tool() == ToolKind.NONE && state.foodLevel() < 6
				&& state.action() == MotionAction.NONE && state.hurtAmount() <= 0.0f
				&& oneShotClipId == null && !emotePlaying()
				&& inspectClipId == null && statusClipId == null;
		if (!hungryWalking) {
			hungerCooldown = Math.max(hungerCooldown, NEED_MIN_RETRY_SECONDS);
			return;
		}
		triggerOneShot(MotionClips.HUNGER_PANG, 1.0f, settings);
		hungerCooldown = NEED_MIN_COOLDOWN
				+ (nextVariation() + 1.0f) * 0.5f * NEED_RANDOM_COOLDOWN;
	}

	private void updateAction(MotionState state, MotionSettings settings, double animationDelta) {
		String desired = chooseActionClip(state, settings);
		if (desired != null) {
			if (!Objects.equals(desired, actionClipId)) {
				actionClipId = desired;
				actionTime = 0.0;
				actionVariation = nextVariation() * MAX_VARIATION;
			}
			actionTime += animationDelta;
			actionWeight = approach(actionWeight, 1.0f, animationDelta, ACTION_FADE_IN_SECONDS);
		} else {
			if (actionClipId != null) {
				actionTime += animationDelta;
			}
			actionWeight = approach(actionWeight, 0.0f, animationDelta, ACTION_FADE_OUT_SECONDS);
			if (actionWeight < 0.0001f) {
				actionWeight = 0.0f;
				actionClipId = null;
				actionTime = 0.0;
			}
		}
	}

	private String chooseActionClip(MotionState state, MotionSettings settings) {
		String id = switch (state.action()) {
			case MINE -> MotionClips.MINE;
			case EAT -> MotionClips.EAT;
			case DRINK -> MotionClips.DRINK;
			case BLOCK -> MotionClips.BLOCK;
			case BOW -> MotionClips.BOW;
			case CROSSBOW_CHARGE -> MotionClips.CROSSBOW_CHARGE;
			case TRIDENT_CHARGE -> MotionClips.TRIDENT_CHARGE;
			case TRIDENT_SPIN -> MotionClips.TRIDENT_SPIN;
			case SPYGLASS -> MotionClips.SPYGLASS;
			case TOOT_HORN -> MotionClips.TOOT_HORN;
			case BRUSH -> MotionClips.BRUSH;
			case FISHING_REEL -> MotionClips.FISHING_REEL;
			case BUNDLE -> MotionClips.BUNDLE;
			case SPEAR -> MotionClips.SPEAR;
			default -> null;
		};
		if (id == null) {
			return null;
		}
		AnimationClip clip = clips.get(id);
		if (clip == null || !settings.active(clip.configId(), clip.category())) {
			return null;
		}
		return id;
	}

	private static float actionSuppression(MotionState state) {
		return switch (state.action()) {
			case MINE -> 0.35f;
			case BOW, CROSSBOW_CHARGE, TRIDENT_CHARGE, TRIDENT_SPIN, SPYGLASS, BLOCK, TOOT_HORN,
					BRUSH, EAT, DRINK, FISHING_REEL, BUNDLE, SPEAR -> 0.65f;
			default -> 0.0f;
		};
	}

	private static float actionProgressScale(MotionState state) {
		return switch (state.action()) {
			case BOW, CROSSBOW_CHARGE, TRIDENT_CHARGE -> 0.35f + 0.65f * state.actionProgress();
			default -> 1.0f;
		};
	}

	private void updateEquipment(MotionState state, MotionSettings settings, double rawDelta) {
		String desired = chooseEquipmentClip(state, settings);
		if (desired != null && !Objects.equals(desired, equipmentClipId)) {
			equipmentClipId = desired;
			equipmentTime = 0.0;
		}
		if (equipmentClipId != null) {
			equipmentTime += rawDelta * settings.speed();
		}
		float target = desired == null ? 0.0f : (state.moving() ? 0.50f : 0.85f);
		if (MotionClips.MACE_READY.equals(desired)) {
			target = 1.0f;
		}
		equipmentWeight = approach(equipmentWeight, target, rawDelta, EQUIPMENT_FADE_SECONDS);
		if (equipmentWeight < 0.0001f) {
			equipmentWeight = 0.0f;
			if (desired == null) {
				equipmentClipId = null;
				equipmentTime = 0.0;
			}
		}
	}

	private String chooseEquipmentClip(MotionState state, MotionSettings settings) {
		if (state.tool() == ToolKind.NONE || state.riding() || state.sleeping() || state.gliding()
				|| state.climbing() || state.crawling() || state.inWater()
				|| state.holdingAction()) {
			return null;
		}

		if (state.tool() == ToolKind.MACE && !state.onGround()
				&& (state.fallDistance() >= MACE_DIVE_FALL_DISTANCE
						|| state.verticalVelocity() < MACE_DIVE_VERTICAL_VELOCITY)) {
			AnimationClip ready = clips.get(MotionClips.MACE_READY);
			if (ready != null && settings.active(ready.configId(), ready.category())) {
				return MotionClips.MACE_READY;
			}
		}
		String id = switch (state.tool()) {
			case SWORD -> MotionClips.TOOL_SWORD;
			case AXE -> MotionClips.TOOL_AXE;
			case PICKAXE -> MotionClips.TOOL_PICKAXE;
			case SHOVEL -> MotionClips.TOOL_SHOVEL;
			case HOE -> MotionClips.TOOL_HOE;
			case MACE -> MotionClips.TOOL_MACE;
			case BOW -> MotionClips.TOOL_BOW;
			case CROSSBOW -> MotionClips.TOOL_CROSSBOW;
			case TRIDENT -> MotionClips.TOOL_TRIDENT;
			case SPEAR -> MotionClips.TOOL_SPEAR;
			case SHIELD -> MotionClips.TOOL_SHIELD;
			case SPYGLASS -> MotionClips.TOOL_SPYGLASS;
			case BRUSH -> MotionClips.TOOL_BRUSH;
			case FISHING_ROD -> MotionClips.TOOL_FISHING_ROD;
			case GOAT_HORN -> MotionClips.TOOL_HORN;
			case TORCH -> MotionClips.TOOL_TORCH;
			case MAP -> MotionClips.TOOL_MAP;
			case COMPASS -> MotionClips.TOOL_COMPASS;
			case CLOCK -> MotionClips.TOOL_CLOCK;
			case SHEARS -> MotionClips.TOOL_SHEARS;
			case FLINT_AND_STEEL -> MotionClips.TOOL_FLINT_AND_STEEL;
			default -> null;
		};
		if (id == null) {
			return null;
		}
		AnimationClip clip = clips.get(id);
		if (clip == null || !settings.active(clip.configId(), clip.category())) {
			return null;
		}
		return id;
	}

	private void updateStatus(MotionState state, MotionSettings settings, double rawDelta,
			double animationDelta) {
		String desired = chooseStatusClip(state, settings);
		if (desired == null) {
			statusWeight = approach(statusWeight, 0.0f, rawDelta, STATUS_FADE_OUT_SECONDS);
			if (statusWeight < 0.0001f) {
				statusWeight = 0.0f;
				statusClipId = null;
				statusTime = 0.0;
			}
			return;
		}

		if (!Objects.equals(desired, statusClipId)) {
			statusClipId = desired;
			statusTime = 0.0;
			statusWeight = 0.0f;
		}
		AnimationClip clip = clips.get(statusClipId);
		if (clip == null) {
			statusClipId = null;
			statusWeight = 0.0f;
			return;
		}
		statusTime += animationDelta;
		if (statusTime >= clip.duration()) {
			statusTime %= clip.duration();
		}
		statusWeight = approach(statusWeight, 1.0f, rawDelta, STATUS_FADE_IN_SECONDS);
	}

	private String chooseStatusClip(MotionState state, MotionSettings settings) {
		String id = null;
		if (state.nauseous()) {
			id = MotionClips.STATUS_NAUSEA;
		} else if (state.poisoned()) {
			id = MotionClips.STATUS_POISON;
		} else if (state.weak()) {
			id = MotionClips.STATUS_WEAK;
		}
		if (id == null) {
			return null;
		}
		AnimationClip clip = clips.get(id);
		if (clip == null || !settings.active(clip.configId(), clip.category())) {
			return null;
		}
		return id;
	}

	private void updateInspection(MotionState state, MotionSettings settings, double rawDelta,
			double animationDelta) {
		inspectCooldown = Math.max(0.0f, inspectCooldown - (float) rawDelta);

		boolean idle = MotionClips.IDLE.equals(currentClipId) && previousClipId == null
				&& state.onGround() && !state.moving() && !state.sneaking()
				&& !state.inWater() && !state.riding() && !state.sleeping()
				&& !state.gliding() && !state.climbing() && !state.crawling()
				&& !state.usingItem() && state.action() == MotionAction.NONE
				&& state.hurtAmount() <= 0.0f && reactionWeight < 0.01f
				&& oneShotClipId == null && !emotePlaying()
				&& ambientClipId == null && ambientWeight < 0.01f
				&& statusClipId == null && statusWeight < 0.01f
				&& equipmentWeight > 0.35f && turnActivity < 0.2f;
		String desired = idle ? inspectClipFor(state.tool()) : null;
		if (desired != null) {
			AnimationClip clip = clips.get(desired);
			if (clip == null || !settings.active(clip.configId(), clip.category())) {
				desired = null;
			}
		}

		if (desired == null) {
			inspectStill = 0.0f;
			fadeOutInspection(rawDelta);
			return;
		}

		inspectStill += (float) rawDelta;
		if (inspectClipId == null) {
			if (inspectWeight > 0.0001f) {
				fadeOutInspection(rawDelta);
				return;
			}
			if (inspectStill >= INSPECT_STILL_SECONDS && inspectCooldown <= 0.0f) {
				inspectClipId = desired;
				inspectTime = 0.0;
				inspectWeight = 0.0f;
				inspectVariation = nextVariation() * MAX_VARIATION;
				inspectCooldown = INSPECT_COOLDOWN_SECONDS;
			}
			return;
		}

		AnimationClip clip = clips.get(inspectClipId);
		if (clip == null || !desired.equals(inspectClipId)) {
			fadeOutInspection(rawDelta);
			return;
		}

		inspectTime += animationDelta;
		if (inspectTime >= clip.duration()) {
			inspectTime = clip.duration() - 0.0001;
		}
		float fadeIn = smoothstep((float) clamp(inspectTime / INSPECT_FADE_IN_SECONDS, 0.0, 1.0));
		float fadeOut = smoothstep((float) clamp(
				(clip.duration() - inspectTime) / INSPECT_FADE_OUT_SECONDS, 0.0, 1.0));
		float target = Math.min(fadeIn, fadeOut);
		inspectWeight = approach(inspectWeight, target, rawDelta, 0.03f);
		if (inspectTime >= clip.duration() - 0.0002 && inspectWeight < 0.001f) {
			inspectClipId = null;
			inspectTime = 0.0;
			inspectWeight = 0.0f;
			inspectCooldown = INSPECT_COOLDOWN_SECONDS;
		}
	}

	private void fadeOutInspection(double rawDelta) {
		inspectWeight = approach(inspectWeight, 0.0f, rawDelta, INSPECT_FADE_OUT_SECONDS);
		if (inspectWeight < 0.0001f) {
			inspectWeight = 0.0f;
			inspectClipId = null;
			inspectTime = 0.0;
		}
	}

	private static String inspectClipFor(ToolKind tool) {
		return switch (tool) {
			case SWORD -> MotionClips.INSPECT_SWORD;
			case PICKAXE -> MotionClips.INSPECT_PICKAXE;
			case SPEAR -> MotionClips.INSPECT_SPEAR;
			case MACE -> MotionClips.INSPECT_MACE;
			default -> null;
		};
	}

	private void updateAmbient(MotionState state, MotionSettings settings, double rawDelta,
			double animationDelta) {
		if (!settings.categoryEnabled(MotionCategory.ENVIRONMENT)) {
			ambientClipId = null;
			ambientTime = 0.0;
			ambientWeight = 0.0f;
			return;
		}

		if (state.sleeping()) {
			if (!MotionClips.AMBIENT_SLEEP.equals(ambientClipId)) {
				startAmbient(MotionClips.AMBIENT_SLEEP, settings);
			}
			ambientTime += animationDelta;
			ambientWeight = approach(ambientWeight, 1.0f, rawDelta, AMBIENT_FADE_IN_SECONDS);
			return;
		}

		if (MotionClips.AMBIENT_SLEEP.equals(ambientClipId)) {
			ambientClipId = null;
			ambientTime = 0.0;
			ambientWeight = 0.0f;
			ambientCooldown = nextAmbientCooldown();
		}

		if (statusClipId != null || statusWeight > 0.01f) {
			ambientWeight = approach(ambientWeight, 0.0f, rawDelta, AMBIENT_FADE_OUT_SECONDS);
			if (ambientWeight < 0.0001f) {
				ambientWeight = 0.0f;
				ambientClipId = null;
				ambientTime = 0.0;
			}
			return;
		}

		environmentCooldown = Math.max(0.0f, environmentCooldown - (float) rawDelta);
		ambientCooldown = Math.max(0.0f, ambientCooldown - (float) rawDelta);

		if (ambientClipId != null) {
			AnimationClip clip = clips.get(ambientClipId);
			ambientTime += animationDelta;
			if (clip == null || ambientTime >= clip.duration()) {
				ambientClipId = null;
				ambientTime = 0.0;
				ambientWeight = 0.0f;
				ambientCooldown = nextAmbientCooldown();
			} else {
				ambientWeight = approach(ambientWeight, 1.0f, rawDelta, AMBIENT_FADE_IN_SECONDS);
				return;
			}
		}

		ambientWeight = approach(ambientWeight, 0.0f, rawDelta, AMBIENT_FADE_OUT_SECONDS);
		if (ambientWeight > 0.001f) {
			return;
		}
		ambientWeight = 0.0f;

		String environment = chooseEnvironmentAmbient(state);
		if (environment != null && environmentCooldown <= 0.0f) {
			if (startAmbient(environment, settings)) {
				environmentCooldown = ENVIRONMENT_COOLDOWN_SECONDS;
			}
			return;
		}

		boolean idle = (MotionClips.IDLE.equals(currentClipId) || MotionClips.SNEAK_IDLE.equals(currentClipId))
				&& !state.moving() && state.action() == MotionAction.NONE
				&& !state.riding() && !state.inWater() && !state.gliding()
				&& !state.climbing() && !state.crawling()
				&& oneShotClipId == null && inspectClipId == null && inspectWeight < 0.01f;
		if (!idle) {
			ambientCooldown = Math.max(ambientCooldown, 1.0f);
			return;
		}
		if (ambientCooldown <= 0.0f) {
			startAmbient(nextIdleAmbient(state), settings);
		}
	}

	private static String chooseEnvironmentAmbient(MotionState state) {
		if (state.onFire()) {
			return MotionClips.AMBIENT_PANIC_FIRE;
		}
		if (state.lowAir()) {
			return MotionClips.AMBIENT_GASP;
		}
		if (state.frozen()) {
			return MotionClips.AMBIENT_SHIVER;
		}
		if (state.wet() && !state.inWater()) {
			return MotionClips.AMBIENT_WET_SHAKE;
		}
		return null;
	}

	private String nextIdleAmbient(MotionState state) {
		if (state.raining() && ambientCursor % 3 == 0) {
			ambientCursor++;
			return MotionClips.AMBIENT_RAIN;
		}
		if (state.hot() && ambientCursor % 3 == 1) {
			ambientCursor++;
			return MotionClips.AMBIENT_HEAT;
		}
		if (state.healthRatio() <= 0.3f && ambientCursor % 3 == 2) {
			ambientCursor++;
			return MotionClips.AMBIENT_LOW_HEALTH;
		}
		if (state.hungry() && ambientCursor % 4 == 3) {
			ambientCursor++;
			return MotionClips.AMBIENT_HUNGRY;
		}
		if (state.night() && ambientCursor % 3 == 0) {
			ambientCursor++;
			return MotionClips.AMBIENT_LOOK_MOON;
		}
		if (state.healthRatio() < 0.5f && ambientCursor % 4 == 1) {
			ambientCursor++;
			return MotionClips.AMBIENT_SIGH;
		}
		String[] sequence = {
				MotionClips.AMBIENT_LOOK,
				MotionClips.AMBIENT_WEIGHT_SHIFT,
				MotionClips.AMBIENT_CHECK_HANDS,
				MotionClips.AMBIENT_STRETCH,
				MotionClips.AMBIENT_TAP_FOOT,
				MotionClips.AMBIENT_YAWN,
				MotionClips.AMBIENT_ROLL_SHOULDERS,
				MotionClips.AMBIENT_CRACK_NECK,
				MotionClips.AMBIENT_SIGH
		};
		String id = sequence[ambientCursor % sequence.length];
		ambientCursor++;
		return id;
	}

	private float nextAmbientCooldown() {
		return 8.0f + (ambientCursor % 5) * 1.5f;
	}

	private boolean startAmbient(String id, MotionSettings settings) {
		AnimationClip clip = clips.get(id);
		if (clip == null || !settings.active(clip.configId(), clip.category())) {
			return false;
		}
		if (!id.equals(ambientClipId)) {
			ambientClipId = id;
			ambientTime = 0.0;
			ambientWeight = 0.0f;
		}
		return true;
	}

	private float ambientEnvelope() {
		if (MotionClips.AMBIENT_SLEEP.equals(ambientClipId)) {
			return 1.0f;
		}
		AnimationClip clip = clips.get(ambientClipId);
		if (clip == null) {
			return 0.0f;
		}
		float remaining = (float) (clip.duration() - ambientTime);
		return clamp(remaining / AMBIENT_FADE_OUT_SECONDS, 0.0f, 1.0f);
	}

	private void updateReaction(MotionState state, MotionSettings settings, double animationDelta) {
		if (state.hurtAmount() <= 0.0f || state.riding() || state.sleeping()) {
			reactionWeight = approach(reactionWeight, 0.0f, animationDelta, REACTION_FADE_OUT_SECONDS);
			if (reactionWeight < 0.0001f) {
				reactionWeight = 0.0f;
				reactionClipId = null;
				reactionTime = 0.0;
			}
			return;
		}

		String desired = chooseReactionClip(state, settings);
		if (desired == null) {
			reactionWeight = approach(reactionWeight, 0.0f, animationDelta, REACTION_FADE_OUT_SECONDS);
			if (reactionWeight < 0.0001f) {
				reactionWeight = 0.0f;
				reactionClipId = null;
				reactionTime = 0.0;
			}
			return;
		}

		if (!Objects.equals(desired, reactionClipId)) {
			reactionClipId = desired;
			reactionTime = 0.0;
			reactionWeight = 0.0f;
		}
		AnimationClip clip = clips.get(reactionClipId);
		if (clip == null) {
			reactionClipId = null;
			reactionWeight = 0.0f;
			return;
		}
		double progress = clamp(1.0 - state.hurtAmount(), 0.0, 1.0);
		reactionTime = Math.min(progress * clip.duration(), clip.duration() - 0.0001);
		float target = smoothstep(clamp(state.hurtAmount() / 0.25f, 0.0f, 1.0f));
		reactionWeight = approach(reactionWeight, target, animationDelta, REACTION_FADE_IN_SECONDS);
	}

	private String chooseReactionClip(MotionState state, MotionSettings settings) {
		String id;
		if (state.action() == MotionAction.BLOCK) {
			id = MotionClips.SHIELD_HIT;
		} else if (state.hurtImpact() > 0.72f) {
			id = MotionClips.EXPLOSION_GUARD;
		} else if (Math.abs(state.hurtSide()) > Math.abs(state.hurtForward())) {
			id = MotionClips.HURT_SIDE;
		} else if (state.hurtForward() > 0.05f) {
			id = MotionClips.HURT_BACK;
		} else {
			id = MotionClips.HURT_FRONT;
		}
		AnimationClip clip = clips.get(id);
		if (clip == null || !settings.active(clip.configId(), clip.category())) {
			return null;
		}
		return id;
	}

	private void updateWeatherHunch(MotionState state, MotionSettings settings, double rawDelta) {
		boolean enabled = settings.categoryEnabled(MotionCategory.ENVIRONMENT)
				&& state.raining() && !state.riding() && !state.sleeping() && !state.gliding();
		float target = enabled ? 1.0f : 0.0f;
		weatherHunch = approach(weatherHunch, target, rawDelta, WEATHER_HUNCH_SECONDS);
	}

	private float nextVariation() {
		variationState = variationState * 1664525 + 1013904223;
		return ((variationState >>> 8) & 0xFFFF) / 32767.5f - 1.0f;
	}

	private static float approach(float current, float target, double delta, float seconds) {
		if (seconds <= 0.0f) {
			return target;
		}
		float smoothing = (float) (1.0 - Math.exp(-delta / seconds));
		return current + (target - current) * smoothing;
	}

	private void triggerOneShot(String id, float impact, MotionSettings settings) {
		triggerOneShot(id, impact, settings, false);
	}

	private void triggerEmote(String id, MotionSettings settings) {
		triggerOneShot(id, 1.0f, settings, true);
	}

	private void triggerOneShot(String id, float impact, MotionSettings settings, boolean emote) {
		AnimationClip clip = clips.get(id);
		if (clip == null || !settings.active(clip.configId(), clip.category())) {
			return;
		}
		if (id.equals(oneShotClipId) && oneShotTime < 0.1) {
			return;
		}
		oneShotClipId = id;
		oneShotTime = 0.0;
		oneShotImpact = clamp(impact, 0.0f, 1.0f);
		oneShotIsEmote = emote;
		oneShotVariation = nextVariation() * MAX_VARIATION;
	}

	private void advanceOneShot(double animationDelta) {
		if (oneShotClipId == null) {
			return;
		}
		AnimationClip clip = clips.get(oneShotClipId);
		oneShotTime += animationDelta;
		if (clip == null || oneShotTime >= clip.duration()) {
			oneShotClipId = null;
			oneShotTime = 0.0;
			oneShotImpact = 1.0f;
			oneShotIsEmote = false;
		}
	}

	private void updateTurnLean(MotionState state, MotionSettings settings, double rawDelta) {
		boolean enabled = settings.active(MotionClips.TURN, MotionCategory.MOVEMENT)
				&& !state.riding() && !state.gliding() && !state.sleeping();
		float turn = enabled ? state.turnRate() : 0.0f;
		float targetLean = 0.0f;
		float targetTwist = 0.0f;
		if (enabled) {
			if (state.moving()) {
				targetLean = clamp(turn * TURN_SCALE, -TURN_LIMIT, TURN_LIMIT);
			} else {
				targetTwist = clamp(turn * TWIST_SCALE, -TWIST_LIMIT, TWIST_LIMIT);
			}
		}
		float smoothing = (float) (1.0 - Math.exp(-rawDelta / TURN_SMOOTHING_SECONDS));
		turnLean += (targetLean - turnLean) * smoothing;
		turnTwist += (targetTwist - turnTwist) * smoothing;
		turnActivity = clamp(Math.abs(turnTwist) / TWIST_LIMIT, 0.0f, 1.0f);

		if (enabled && !state.moving() && !state.inWater() && !state.climbing() && !state.crawling()) {
			turnStep = (float) ((turnStep + turnActivity * rawDelta * STEP_FREQUENCY) % TWO_PI);
		}
	}

	private void updateElytra(MotionState state, MotionSettings settings, double rawDelta) {
		boolean enabled = settings.active(MotionClips.ELYTRA, MotionCategory.MOVEMENT) && state.gliding();
		float targetLean = enabled
				? clamp(state.turnRate() * ELYTRA_LEAN_SCALE, -ELYTRA_LEAN_LIMIT, ELYTRA_LEAN_LIMIT)
				: 0.0f;
		float targetPitch = enabled
				? clamp(-state.verticalVelocity() * ELYTRA_PITCH_SCALE, -ELYTRA_PITCH_LIMIT, ELYTRA_PITCH_LIMIT)
				: 0.0f;
		float targetSweep = enabled
				? clamp(state.horizontalSpeed() * ELYTRA_SWEEP_SCALE, 0.0f, ELYTRA_SWEEP_LIMIT)
				: 0.0f;
		float smoothing = (float) (1.0 - Math.exp(-rawDelta / ELYTRA_SMOOTHING_SECONDS));
		elytraLean += (targetLean - elytraLean) * smoothing;
		elytraPitch += (targetPitch - elytraPitch) * smoothing;
		elytraSweep += (targetSweep - elytraSweep) * smoothing;
	}

	private void updateWaterShake(double rawDelta) {
		if (waterShake <= 0.0001f) {
			waterShake = 0.0f;
			return;
		}
		waterShake *= (float) Math.exp(-rawDelta / WATER_SHAKE_DECAY_SECONDS);
		waterShakePhase = (float) ((waterShakePhase + rawDelta * WATER_SHAKE_FREQUENCY) % TWO_PI);
	}

	private float waterShakeAmplitude(MotionState state, MotionSettings settings) {
		boolean waterAnimation = settings.active(MotionClips.FLOAT, MotionCategory.MOVEMENT)
				|| settings.active(MotionClips.SWIM, MotionCategory.MOVEMENT)
				|| settings.active(MotionClips.SWIM_UNDER, MotionCategory.MOVEMENT);
		if (!waterAnimation) {
			return 0.0f;
		}
		return clamp(0.55f + Math.abs(state.verticalVelocity()) * 1.2f, 0.55f, 1.0f);
	}

	private Pose buildPose(MotionState state, MotionSettings settings) {
		Pose result = Pose.ZERO;
		float currentWeight = 1.0f;
		float previousWeight = 0.0f;
		float gait = clamp(state.gaitAmount() * GAIT_SCALE, 0.0f, 1.0f);

		float locomotionScale = 1.0f - actionSuppression(state) * actionWeight;

		if (previousClipId != null && transitionDuration > 0.0) {
			float progress = smoothstep((float) clamp(transitionElapsed / transitionDuration, 0.0, 1.0));
			currentWeight = progress;
			previousWeight = 1.0f - progress;
		}

		if (currentClipId != null) {
			AnimationClip clip = clips.get(currentClipId);
			if (clip != null) {
				float scale = currentWeight * locomotionScale * (clip.phaseLocked() ? gait : 1.0f);
				result = result.add(clip.sample(currentTime).scale(scale));
			}
		}
		if (previousClipId != null) {
			AnimationClip clip = clips.get(previousClipId);
			if (clip != null) {
				float scale = previousWeight * locomotionScale * (clip.phaseLocked() ? gait : 1.0f);
				result = result.add(clip.sample(previousTime).scale(scale));
			}
		}

		if (oneShotClipId != null) {
			AnimationClip clip = clips.get(oneShotClipId);
			if (clip != null) {
				float fadeIn = smoothstep((float) clamp(oneShotTime / FADE_IN_SECONDS, 0.0, 1.0));
				float fadeOut = smoothstep(
						(float) clamp((clip.duration() - oneShotTime) / FADE_OUT_SECONDS, 0.0, 1.0));
				float weight = Math.min(fadeIn, fadeOut) * oneShotImpact * (1.0f + oneShotVariation);
				result = result.add(sampledLayer(oneShotClipId, oneShotTime, weight, state.leftHanded()));
			}
		}

		if (actionClipId != null && actionWeight > 0.0001f) {
			float weight = actionWeight * actionProgressScale(state) * (1.0f + actionVariation);
			result = result.add(sampledLayer(actionClipId, actionTime, weight, state.leftHanded()));
		}

		if (equipmentClipId != null && equipmentWeight > 0.0001f) {
			float weight = equipmentWeight * (1.0f - inspectWeight * INSPECT_EQUIPMENT_SUPPRESSION);
			if (weight > 0.0001f) {
				result = result.add(sampledLayer(equipmentClipId, equipmentTime, weight,
						state.leftHanded()));
			}
		}

		if (inspectClipId != null && inspectWeight > 0.0001f) {
			float weight = inspectWeight * (1.0f + inspectVariation);
			result = result.add(sampledLayer(inspectClipId, inspectTime, weight, state.leftHanded()));
		}

		if (ambientClipId != null && ambientWeight > 0.0001f) {
			float weight = ambientWeight * ambientEnvelope();
			result = result.add(sampledLayer(ambientClipId, ambientTime, weight, state.leftHanded()));
		}

		if (statusClipId != null && statusWeight > 0.0001f) {
			result = result.add(sampledLayer(statusClipId, statusTime, statusWeight, state.leftHanded()));
		}

		if (reactionClipId != null && reactionWeight > 0.0001f) {
			boolean mirrorReaction = MotionClips.HURT_SIDE.equals(reactionClipId)
					&& state.hurtSide() < 0.0f;
			result = result.add(sampledLayer(reactionClipId, reactionTime, reactionWeight, mirrorReaction));
		}

		if (weatherHunch > 0.0001f) {
			float hunch = weatherHunch;
			result = result.add(Pose.builder()
					.pitch(Bone.BODY, 2.8f * hunch)
					.pitch(Bone.HEAD, 2.2f * hunch)
					.pitch(Bone.RIGHT_ARM, 3.0f * hunch)
					.pitch(Bone.LEFT_ARM, 3.0f * hunch)
					.roll(Bone.RIGHT_ARM, 2.5f * hunch)
					.roll(Bone.LEFT_ARM, -2.5f * hunch)
					.build());
		}

		if (MotionClips.CLIMB.equals(currentClipId) || MotionClips.CLIMB.equals(previousClipId)) {
			float look = clamp(-state.verticalVelocity() * CLIMB_LOOK_SCALE,
					-CLIMB_LOOK_LIMIT, CLIMB_LOOK_LIMIT);
			result = result.add(Pose.builder()
					.pitch(Bone.HEAD, look)
					.pitch(Bone.BODY, -look * 0.2f)
					.build());
		}

		if (Math.abs(elytraLean) > 0.0001f || Math.abs(elytraPitch) > 0.0001f
				|| Math.abs(elytraSweep) > 0.0001f) {
			result = result.add(Pose.builder()
					.roll(Bone.BODY, -elytraLean * 0.55f)
					.yaw(Bone.BODY, elytraLean * 0.45f)
					.pitch(Bone.BODY, elytraPitch * 0.35f)
					.roll(Bone.HEAD, -elytraLean * 0.65f)
					.yaw(Bone.HEAD, elytraLean * 1.0f)
					.pitch(Bone.HEAD, elytraPitch * 1.1f)
					.roll(Bone.RIGHT_ARM, -elytraLean * 0.35f)
					.roll(Bone.LEFT_ARM, elytraLean * 0.35f)
					.pitch(Bone.RIGHT_ARM, elytraSweep * 0.5f)
					.pitch(Bone.LEFT_ARM, elytraSweep * 0.5f)
					.pitch(Bone.RIGHT_LEG, -elytraPitch * 0.30f)
					.pitch(Bone.LEFT_LEG, -elytraPitch * 0.30f)
					.yaw(Bone.RIGHT_LEG, elytraLean * 0.20f)
					.yaw(Bone.LEFT_LEG, elytraLean * 0.20f)
					.build());
		}

		if (waterShake > 0.0001f) {
			float shake = waterShake * (float) Math.sin(waterShakePhase);
			float settle = waterShake * (float) Math.sin(waterShakePhase * 0.5f + 0.8f);
			result = result.add(Pose.builder()
					.roll(Bone.BODY, 2.5f * shake)
					.yaw(Bone.BODY, 1.5f * settle)
					.pitch(Bone.BODY, 0.8f * settle)
					.roll(Bone.HEAD, -1.8f * shake)
					.yaw(Bone.HEAD, 1.2f * settle)
					.pitch(Bone.HEAD, 1.0f * settle)
					.roll(Bone.RIGHT_ARM, 2.0f * shake)
					.roll(Bone.LEFT_ARM, -2.0f * shake)
					.offset(0.0f, 0.25f * settle, 0.0f)
					.build());
		}

		if (Math.abs(turnLean) > 0.0001f || Math.abs(turnTwist) > 0.0001f) {
			float activity = (state.inWater() || state.moving() || state.climbing() || state.crawling())
					? 0.0f
					: turnActivity;
			float step = (float) Math.sin(turnStep);
			float legAmp = 9.0f * activity;
			float armAmp = 6.0f * activity;
			result = result.add(Pose.builder()
					.roll(Bone.BODY, -turnLean + turnTwist * 0.15f)
					.yaw(Bone.BODY, -turnTwist * 0.5f)
					.roll(Bone.HEAD, turnLean * 0.5f)
					.yaw(Bone.HEAD, turnTwist * 0.8f + turnLean * 0.5f)
					.roll(Bone.RIGHT_ARM, -turnLean * 0.4f)
					.roll(Bone.LEFT_ARM, turnLean * 0.4f)
					.yaw(Bone.RIGHT_ARM, -turnTwist * 0.3f)
					.yaw(Bone.LEFT_ARM, -turnTwist * 0.3f)
					.pitch(Bone.RIGHT_LEG, step * legAmp)
					.pitch(Bone.LEFT_LEG, -step * legAmp)
					.pitch(Bone.RIGHT_ARM, -step * armAmp)
					.pitch(Bone.LEFT_ARM, step * armAmp)
					.build());
		}

		return result.scale(settings.intensity()).clampedWithArms(MAX_ROTATION_DEGREES,
				MAX_ARM_ROTATION_DEGREES);
	}

	private Pose sampledLayer(String clipId, double time, float weight, boolean mirror) {
		AnimationClip clip = clips.get(clipId);
		if (clip == null || weight <= 0.0001f) {
			return Pose.ZERO;
		}
		Pose layer = clip.sample(time).scale(weight);
		return mirror ? layer.mirrored() : layer;
	}

	private static double advanceClipTime(AnimationClip clip, MotionState state, double current, double delta) {
		if (clip != null && clip.phaseLocked()) {
			double cycle = state.walkPhase() * WALK_PHASE_SCALE / (Math.PI * 2.0);
			cycle -= Math.floor(cycle);
			return cycle * clip.duration();
		}
		return current + delta;
	}

	private static float smoothstep(float t) {
		return t * t * (3.0f - 2.0f * t);
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}

	private static float clamp(float value, float min, float max) {
		return Math.max(min, Math.min(max, value));
	}
}
