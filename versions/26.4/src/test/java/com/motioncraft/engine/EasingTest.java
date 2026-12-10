package com.motioncraft.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EasingTest {
	@Test
	void todasLasCurvasEmpiezanYTerminanEnLosExtremos() {
		for (Easing easing : Easing.values()) {
			assertEquals(0.0f, easing.apply(0.0f), 0.0001f, easing.name());
			assertEquals(1.0f, easing.apply(1.0f), 0.0001f, easing.name());
		}
	}

	@Test
	void linealEsIdentidad() {
		assertEquals(0.25f, Easing.LINEAR.apply(0.25f), 0.0001f);
	}
}
