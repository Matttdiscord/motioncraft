package com.motioncraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class RelayLimiterTest {
	@Test
	void permiteHastaElLimiteYDentroDeLaVentana() {
		RelayLimiter limiter = new RelayLimiter(3, 2.0);
		UUID player = UUID.randomUUID();

		assertTrue(limiter.allow(player, 1_000L));
		assertTrue(limiter.allow(player, 1_100L));
		assertTrue(limiter.allow(player, 1_200L));
		assertFalse(limiter.allow(player, 1_300L));
	}

	@Test
	void vuelveAPermitirCuandoTerminaLaVentana() {
		RelayLimiter limiter = new RelayLimiter(1, 1.0);
		UUID player = UUID.randomUUID();

		assertTrue(limiter.allow(player, 5_000L));
		assertFalse(limiter.allow(player, 5_500L));
		assertTrue(limiter.allow(player, 6_001L));
	}

	@Test
	void limitaCadaJugadorPorSeparado() {
		RelayLimiter limiter = new RelayLimiter(1, 2.0);
		UUID first = UUID.randomUUID();
		UUID second = UUID.randomUUID();

		assertTrue(limiter.allow(first, 100L));
		assertFalse(limiter.allow(first, 200L));
		assertTrue(limiter.allow(second, 200L));
	}

	@Test
	void unRelojQueRetrocedeNoBloqueaParaSiempre() {
		RelayLimiter limiter = new RelayLimiter(1, 1.0);
		UUID player = UUID.randomUUID();

		assertTrue(limiter.allow(player, 10_000L));
		assertTrue(limiter.allow(player, 9_000L));
	}

	@Test
	void normalizaElLimiteYLaVentana() {
		RelayLimiter limiter = new RelayLimiter(0, -4.0);

		assertEquals(1, limiter.maxEmotes());
		assertTrue(limiter.windowMillis() >= 1L);
	}
}
