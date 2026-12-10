package com.motioncraft.engine;

public record MotionState(
		boolean onGround,
		boolean inWater,
		boolean underWater,
		boolean swimming,
		boolean sprinting,
		boolean sneaking,
		boolean riding,
		boolean usingItem,
		boolean mining,
		float horizontalSpeed,
		float verticalVelocity,
		float turnRate,
		float healthRatio,
		int airTicks,
		float fallDistance,
		float walkPhase,
		boolean gliding,
		float gaitAmount,
		boolean climbing,
		boolean crawling,
		MotionAction action,
		float actionProgress,
		int actionTicks,
		float swingProgress,
		ToolKind tool,
		boolean onFire,
		boolean frozen,
		boolean wet,
		boolean lowAir,
		boolean sleeping,
		boolean night,
		float hurtAmount,
		float hurtSide,
		float hurtForward,
		float hurtImpact,
		boolean leftHanded,
		boolean raining,
		boolean hot,
		boolean hungry,
		int foodLevel,
		boolean nauseous,
		boolean poisoned,
		boolean weak,
		Emote emote) {
	public MotionState(boolean onGround, boolean inWater, boolean underWater, boolean swimming,
			boolean sprinting, boolean sneaking, boolean riding, boolean usingItem, boolean mining,
			float horizontalSpeed, float verticalVelocity, float turnRate, float healthRatio, int airTicks,
			float fallDistance, float walkPhase, boolean gliding, float gaitAmount,
			boolean climbing, boolean crawling) {
		this(onGround, inWater, underWater, swimming, sprinting, sneaking, riding, usingItem, mining,
				horizontalSpeed, verticalVelocity, turnRate, healthRatio, airTicks, fallDistance, walkPhase,
				gliding, gaitAmount, climbing, crawling, MotionAction.NONE, 0.0f, 0, 0.0f, ToolKind.NONE,
				false, false, false, false, false, false,
				0.0f, 0.0f, 0.0f, 0.0f, false, false, false, false, 20, false, false, false, Emote.NONE);
	}

	public MotionState(boolean onGround, boolean inWater, boolean underWater, boolean swimming,
			boolean sprinting, boolean sneaking, boolean riding, boolean usingItem, boolean mining,
			float horizontalSpeed, float verticalVelocity, float turnRate, float healthRatio, int airTicks,
			float fallDistance, float walkPhase, boolean gliding, float gaitAmount) {
		this(onGround, inWater, underWater, swimming, sprinting, sneaking, riding, usingItem, mining,
				horizontalSpeed, verticalVelocity, turnRate, healthRatio, airTicks, fallDistance, walkPhase,
				gliding, gaitAmount, false, false);
	}

	public MotionState(boolean onGround, boolean inWater, boolean sprinting, boolean sneaking, boolean riding,
			boolean usingItem, boolean mining, float horizontalSpeed, float verticalVelocity, float turnRate,
			float healthRatio, int airTicks, float fallDistance) {
		this(onGround, inWater, false, false, sprinting, sneaking, riding, usingItem, mining, horizontalSpeed,
				verticalVelocity, turnRate, healthRatio, airTicks, fallDistance, 0.0f, false, 1.0f);
	}

	public MotionState(boolean onGround, boolean inWater, boolean sprinting, boolean sneaking, boolean riding,
			boolean usingItem, boolean mining, float horizontalSpeed, float verticalVelocity, float turnRate,
			float healthRatio, int airTicks, float fallDistance, float walkPhase) {
		this(onGround, inWater, false, false, sprinting, sneaking, riding, usingItem, mining, horizontalSpeed,
				verticalVelocity, turnRate, healthRatio, airTicks, fallDistance, walkPhase, false, 1.0f);
	}

	public MotionState {
		horizontalSpeed = Math.max(0.0f, finiteOrZero(horizontalSpeed));
		verticalVelocity = finiteOrZero(verticalVelocity);
		turnRate = finiteOrZero(turnRate);
		healthRatio = clamp(healthRatio, 0.0f, 1.0f);
		airTicks = Math.max(0, airTicks);
		fallDistance = Math.max(0.0f, finiteOrZero(fallDistance));
		walkPhase = finiteOrZero(walkPhase);
		gaitAmount = clamp(finiteOrZero(gaitAmount), 0.0f, 1.0f);
		action = action == null ? MotionAction.NONE : action;
		actionProgress = clamp(finiteOrZero(actionProgress), 0.0f, 1.0f);
		actionTicks = Math.max(0, actionTicks);
		swingProgress = clamp(finiteOrZero(swingProgress), 0.0f, 1.0f);
		tool = tool == null ? ToolKind.NONE : tool;
		hurtAmount = clamp(finiteOrZero(hurtAmount), 0.0f, 1.0f);
		hurtSide = clamp(finiteOrZero(hurtSide), -1.0f, 1.0f);
		hurtForward = clamp(finiteOrZero(hurtForward), -1.0f, 1.0f);
		hurtImpact = clamp(finiteOrZero(hurtImpact), 0.0f, 1.0f);
		foodLevel = Math.max(0, Math.min(20, foodLevel));

		hungry = hungry || foodLevel < 6;
		emote = emote == null ? Emote.NONE : emote;
	}

	public boolean moving() {
		return horizontalSpeed > 0.03f;
	}

	public boolean ascending() {
		return !onGround && verticalVelocity > 0.0f;
	}

	public boolean acting() {
		return action != MotionAction.NONE;
	}

	public boolean holdingAction() {
		return action.hold();
	}

	public static Builder builder() {
		return new Builder();
	}

	public static final class Builder {
		private boolean onGround = true;
		private boolean inWater;
		private boolean underWater;
		private boolean swimming;
		private boolean sprinting;
		private boolean sneaking;
		private boolean riding;
		private boolean usingItem;
		private boolean mining;
		private float horizontalSpeed;
		private float verticalVelocity;
		private float turnRate;
		private float healthRatio = 1.0f;
		private int airTicks = 300;
		private float fallDistance;
		private float walkPhase;
		private boolean gliding;
		private float gaitAmount = 1.0f;
		private boolean climbing;
		private boolean crawling;
		private MotionAction action = MotionAction.NONE;
		private float actionProgress;
		private int actionTicks;
		private float swingProgress;
		private ToolKind tool = ToolKind.NONE;
		private boolean onFire;
		private boolean frozen;
		private boolean wet;
		private boolean lowAir;
		private boolean sleeping;
		private boolean night;
		private float hurtAmount;
		private float hurtSide;
		private float hurtForward;
		private float hurtImpact;
		private boolean leftHanded;
		private boolean raining;
		private boolean hot;
		private boolean hungry;
		private int foodLevel = 20;
		private boolean nauseous;
		private boolean poisoned;
		private boolean weak;
		private Emote emote = Emote.NONE;

		private Builder() {
		}

		public Builder onGround(boolean value) {
			this.onGround = value;
			return this;
		}

		public Builder inWater(boolean value) {
			this.inWater = value;
			return this;
		}

		public Builder underWater(boolean value) {
			this.underWater = value;
			return this;
		}

		public Builder swimming(boolean value) {
			this.swimming = value;
			return this;
		}

		public Builder sprinting(boolean value) {
			this.sprinting = value;
			return this;
		}

		public Builder sneaking(boolean value) {
			this.sneaking = value;
			return this;
		}

		public Builder riding(boolean value) {
			this.riding = value;
			return this;
		}

		public Builder usingItem(boolean value) {
			this.usingItem = value;
			return this;
		}

		public Builder mining(boolean value) {
			this.mining = value;
			return this;
		}

		public Builder horizontalSpeed(float value) {
			this.horizontalSpeed = value;
			return this;
		}

		public Builder verticalVelocity(float value) {
			this.verticalVelocity = value;
			return this;
		}

		public Builder turnRate(float value) {
			this.turnRate = value;
			return this;
		}

		public Builder healthRatio(float value) {
			this.healthRatio = value;
			return this;
		}

		public Builder airTicks(int value) {
			this.airTicks = value;
			return this;
		}

		public Builder fallDistance(float value) {
			this.fallDistance = value;
			return this;
		}

		public Builder walkPhase(float value) {
			this.walkPhase = value;
			return this;
		}

		public Builder gliding(boolean value) {
			this.gliding = value;
			return this;
		}

		public Builder gaitAmount(float value) {
			this.gaitAmount = value;
			return this;
		}

		public Builder climbing(boolean value) {
			this.climbing = value;
			return this;
		}

		public Builder crawling(boolean value) {
			this.crawling = value;
			return this;
		}

		public Builder action(MotionAction value) {
			this.action = value;
			return this;
		}

		public Builder actionProgress(float value) {
			this.actionProgress = value;
			return this;
		}

		public Builder actionTicks(int value) {
			this.actionTicks = value;
			return this;
		}

		public Builder swingProgress(float value) {
			this.swingProgress = value;
			return this;
		}

		public Builder tool(ToolKind value) {
			this.tool = value;
			return this;
		}

		public Builder onFire(boolean value) {
			this.onFire = value;
			return this;
		}

		public Builder frozen(boolean value) {
			this.frozen = value;
			return this;
		}

		public Builder wet(boolean value) {
			this.wet = value;
			return this;
		}

		public Builder lowAir(boolean value) {
			this.lowAir = value;
			return this;
		}

		public Builder sleeping(boolean value) {
			this.sleeping = value;
			return this;
		}

		public Builder night(boolean value) {
			this.night = value;
			return this;
		}

		public Builder hurtAmount(float value) {
			this.hurtAmount = value;
			return this;
		}

		public Builder hurtSide(float value) {
			this.hurtSide = value;
			return this;
		}

		public Builder hurtForward(float value) {
			this.hurtForward = value;
			return this;
		}

		public Builder hurtImpact(float value) {
			this.hurtImpact = value;
			return this;
		}

		public Builder leftHanded(boolean value) {
			this.leftHanded = value;
			return this;
		}

		public Builder raining(boolean value) {
			this.raining = value;
			return this;
		}

		public Builder hot(boolean value) {
			this.hot = value;
			return this;
		}

		public Builder hungry(boolean value) {
			this.hungry = value;
			return this;
		}

		public Builder foodLevel(int value) {
			this.foodLevel = value;
			return this;
		}

		public Builder nauseous(boolean value) {
			this.nauseous = value;
			return this;
		}

		public Builder poisoned(boolean value) {
			this.poisoned = value;
			return this;
		}

		public Builder weak(boolean value) {
			this.weak = value;
			return this;
		}

		public Builder emote(Emote value) {
			this.emote = value;
			return this;
		}

		public MotionState build() {
			return new MotionState(onGround, inWater, underWater, swimming, sprinting, sneaking, riding,
					usingItem, mining, horizontalSpeed, verticalVelocity, turnRate, healthRatio, airTicks,
					fallDistance, walkPhase, gliding, gaitAmount, climbing, crawling, action, actionProgress,
					actionTicks, swingProgress, tool, onFire, frozen, wet, lowAir, sleeping, night,
					hurtAmount, hurtSide, hurtForward, hurtImpact, leftHanded, raining, hot, hungry,
					foodLevel, nauseous, poisoned, weak, emote);
		}
	}

	private static float finiteOrZero(float value) {
		return Float.isFinite(value) ? value : 0.0f;
	}

	private static float clamp(float value, float min, float max) {
		return Math.max(min, Math.min(max, value));
	}
}
