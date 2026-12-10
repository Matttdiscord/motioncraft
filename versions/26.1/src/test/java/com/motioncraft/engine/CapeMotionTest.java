package com.motioncraft.engine;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CapeMotionTest {
	@Test
	void laCapaFlotaAunqueElJugadorEsteQuieto() {
		CapeMotion.Offsets first = CapeMotion.offsets(0.0, 0.0f, 0.0f);
		CapeMotion.Offsets later = CapeMotion.offsets(0.7, 0.0f, 0.0f);

		assertTrue(Math.abs(first.flap() - later.flap()) > 0.0001f);
	}

	@Test
	void laCapaAcompanaElGiro() {
		CapeMotion.Offsets turningRight = CapeMotion.offsets(0.0, 0.0f, 180.0f);
		CapeMotion.Offsets turningLeft = CapeMotion.offsets(0.0, 0.0f, -180.0f);

		assertTrue(turningRight.lean2() < 0.0f);
		assertTrue(turningLeft.lean2() > 0.0f);
	}

	@Test
	void laVelocidadAnadeTurbulenciaLateral() {
		CapeMotion.Offsets idle = CapeMotion.offsets(0.0, 0.0f, 0.0f);
		CapeMotion.Offsets fast = CapeMotion.offsets(0.0, 0.5f, 0.0f, 0.0f, false);

		assertTrue(Math.abs(fast.lean()) > Math.abs(idle.lean()));
		assertTrue(Math.abs(fast.lean2()) > Math.abs(idle.lean2()));
		assertTrue(Math.abs(fast.lean()) <= 14.0f);
		assertTrue(Math.abs(fast.lean2()) <= 14.0f);
	}

	@Test
	void laCaidaRapidaTambienMueveLaCapa() {
		CapeMotion.Offsets falling = CapeMotion.offsets(0.0, 0.0f, -0.8f, 0.0f, false);

		assertTrue(Math.abs(falling.lean()) > 0.1f);
		assertTrue(Math.abs(falling.flap()) > 0.1f);
	}

	@Test
	void elPlaneoMantieneLaTurbulenciaAunqueLaVelocidadSeaBaja() {
		CapeMotion.Offsets gliding = CapeMotion.offsets(0.0, 0.0f, 0.0f, 0.0f, true);
		CapeMotion.Offsets idle = CapeMotion.offsets(0.0, 0.0f, 0.0f, 0.0f, false);

		assertTrue(Math.abs(gliding.lean()) > Math.abs(idle.lean()));
	}

	@Test
	void losDesplazamientosSiempreEstanAcotados() {
		for (int i = 0; i < 200; i++) {
			CapeMotion.Offsets offsets = CapeMotion.offsets(i * 0.05, 1.0f, 1.0f, 400.0f, true);
			assertTrue(Math.abs(offsets.flap()) <= 14.0f);
			assertTrue(Math.abs(offsets.lean()) <= 14.0f);
			assertTrue(Math.abs(offsets.lean2()) <= 14.0f);
		}
	}
}
