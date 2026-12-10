package com.motioncraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RelayConfigTest {
	@Test
	void losValoresPorDefectoSonPrudentes() {
		RelayConfig config = RelayConfig.defaults();

		assertTrue(config.enabled);
		assertEquals(64.0, config.radius, 0.0001);
		assertEquals(6, config.maxEmotes);
		assertEquals(2.0, config.windowSeconds, 0.0001);
	}

	@Test
	void normalizaValoresFueraDeRango() {
		RelayConfig config = new RelayConfig();
		config.radius = -10.0;
		config.maxEmotes = 0;
		config.windowSeconds = 500.0;

		config.normalize();

		assertEquals(8.0, config.radius, 0.0001);
		assertEquals(1, config.maxEmotes);
		assertEquals(60.0, config.windowSeconds, 0.0001);
	}

	@Test
	void sobreviveAUnViajeDeIdaYVueltaEnJson() {
		RelayConfig config = new RelayConfig();
		config.radius = 32.0;
		config.enabled = false;
		config.maxEmotes = 2;

		RelayConfig restored = RelayConfigIO.fromJson(RelayConfigIO.toJson(config));

		assertEquals(32.0, restored.radius, 0.0001);
		assertEquals(2, restored.maxEmotes);
		assertTrue(!restored.enabled);
	}

	@Test
	void unJsonCorruptoVuelveALosValoresPorDefecto() {
		RelayConfig restored = RelayConfigIO.fromJson("{ esto no es json");

		assertTrue(restored.enabled);
		assertEquals(RelayConfig.defaults().radius, restored.radius, 0.0001);
	}
}
