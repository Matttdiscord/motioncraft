package com.motioncraft.engine;

public enum Easing {
	LINEAR {
		@Override
		public float apply(float t) {
			return t;
		}
	},
	SINE_IN_OUT {
		@Override
		public float apply(float t) {
			return (float) (-(Math.cos(Math.PI * t) - 1.0) / 2.0);
		}
	},
	QUAD_IN_OUT {
		@Override
		public float apply(float t) {
			return t < 0.5f ? 2.0f * t * t : 1.0f - (float) Math.pow(-2.0 * t + 2.0, 2.0) / 2.0f;
		}
	},
	CUBIC_IN_OUT {
		@Override
		public float apply(float t) {
			return t < 0.5f ? 4.0f * t * t * t : 1.0f - (float) Math.pow(-2.0 * t + 2.0, 3.0) / 2.0f;
		}
	};

	public abstract float apply(float t);
}
