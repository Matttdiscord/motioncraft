package com.motioncraft.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class MotionEngineTest {
	private static final double FRAME = 1.0 / 60.0;
	private static final MotionSettings SETTINGS = MotionSettings.defaults(MotionClips.configIds());

	@Test
	void eligeCaminarCuandoHayMovimiento() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, false, false, 0.12f, 0.0f), SETTINGS, FRAME);

		assertEquals(MotionClips.WALK, engine.currentClipId());
	}

	@Test
	void eligeCorrerCuandoElJugadorEsprinta() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, true, false, 0.24f, 0.0f), SETTINGS, FRAME);

		assertEquals(MotionClips.RUN, engine.currentClipId());
	}

	@Test
	void eligeNadarEnLaSuperficieDentroDelAgua() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState surface = new MotionState(false, true, false, true, false, false, false, false, false,
				0.10f, 0.0f, 0.0f, 1.0f, 300, 0.0f, 0.0f, false, 1.0f);

		engine.update(surface, SETTINGS, FRAME);

		assertEquals(MotionClips.SWIM_SURFACE, engine.currentClipId());
	}

	@Test
	void enAguaPocoProfundaCaminaSobreElFondo() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, true, false, false, 0.10f, 0.0f), SETTINGS, FRAME);

		assertEquals(MotionClips.WALK, engine.currentClipId());
	}

	@Test
	void flotaQuietoDentroDelAgua() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState floating = new MotionState(false, true, false, false, false, false, false,
				0.0f, -0.1f, 0.0f, 1.0f, 300, 0.0f);

		engine.update(floating, SETTINGS, FRAME);

		assertEquals(MotionClips.FLOAT, engine.currentClipId());
	}

	@Test
	void nadaSumergidoBajoElAgua() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState under = new MotionState(false, true, true, false, false, false, false, false, false,
				0.10f, 0.0f, 0.0f, 1.0f, 300, 0.0f, 0.0f, false, 1.0f);

		engine.update(under, SETTINGS, FRAME);

		assertEquals(MotionClips.SWIM_UNDER, engine.currentClipId());
	}

	@Test
	void eligeCaerEnElAire() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(false, false, false, false, 0.10f, -0.4f), SETTINGS, FRAME);

		assertEquals(MotionClips.FALL, engine.currentClipId());
	}

	@Test
	void eligeReposoSinMovimiento() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, false, false, 0.0f, 0.0f), SETTINGS, FRAME);

		assertEquals(MotionClips.IDLE, engine.currentClipId());
	}

	@Test
	void eligeAgacharseCaminandoSiSeMueve() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, false, true, 0.08f, 0.0f), SETTINGS, FRAME);

		assertEquals(MotionClips.SNEAK_WALK, engine.currentClipId());
	}

	@Test
	void agachadoQuietoNoMueveLasPiernas() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, false, true, 0.0f, 0.0f), SETTINGS, FRAME);

		assertEquals(MotionClips.SNEAK_IDLE, engine.currentClipId());
		assertEquals(0.0f, engine.pose().pitch(Bone.RIGHT_LEG), 0.0001f);
		assertEquals(0.0f, engine.pose().pitch(Bone.LEFT_LEG), 0.0001f);
	}

	@Test
	void noUsaLaCaidaDentroDelAguaSinMovimiento() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState floating = new MotionState(false, true, false, false, false, false, false,
				0.0f, -0.1f, 0.0f, 1.0f, 300, 0.0f);

		engine.update(floating, SETTINGS, FRAME);

		assertEquals(MotionClips.FLOAT, engine.currentClipId());
	}

	@Test
	void laLocomocionSigueLaFaseDeLosPasos() {
		MotionEngine forward = new MotionEngine(MotionClips.defaults());
		MotionEngine halfCycle = new MotionEngine(MotionClips.defaults());
		float halfPhase = (float) (Math.PI / 0.6662);

		forward.update(state(true, false, false, false, 0.12f, 0.0f, 0.0f), SETTINGS, FRAME);
		halfCycle.update(state(true, false, false, false, 0.12f, 0.0f, halfPhase), SETTINGS, FRAME);

		assertEquals(-forward.pose().yaw(Bone.BODY), halfCycle.pose().yaw(Bone.BODY), 0.01f);
	}

	@Test
	void laCapaSecundariaCreceConLaZancadaReal() {
		MotionEngine slow = new MotionEngine(MotionClips.defaults());
		MotionEngine full = new MotionEngine(MotionClips.defaults());

		slow.update(stateWithGait(true, 0.12f, 0.0f, 0.10f), SETTINGS, FRAME);
		full.update(stateWithGait(true, 0.12f, 0.0f, 1.00f), SETTINGS, FRAME);

		assertTrue(Math.abs(slow.pose().yaw(Bone.BODY)) < Math.abs(full.pose().yaw(Bone.BODY)));
	}

	@Test
	void noUsaLaCaidaMientrasSubeEnElSalto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState ground = state(true, false, false, false, 0.0f, 0.0f);
		MotionState ascending = new MotionState(false, false, false, false, false, false, false,
				0.10f, 0.5f, 0.0f, 1.0f, 300, 0.0f);

		engine.update(ground, SETTINGS, FRAME);
		engine.update(ascending, SETTINGS, FRAME);

		assertEquals(MotionClips.JUMP, engine.oneShotClipId());
		assertNull(engine.currentClipId());
	}

	@Test
	void usaLaCaidaAlEmpezarADescender() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState ground = state(true, false, false, false, 0.0f, 0.0f);
		MotionState ascending = new MotionState(false, false, false, false, false, false, false,
				0.10f, 0.5f, 0.0f, 1.0f, 300, 0.0f);
		MotionState descending = new MotionState(false, false, false, false, false, false, false,
				0.10f, -0.4f, 0.0f, 1.0f, 300, 0.0f);

		engine.update(ground, SETTINGS, FRAME);
		engine.update(ascending, SETTINGS, FRAME);
		engine.update(descending, SETTINGS, FRAME);

		assertEquals(MotionClips.FALL, engine.currentClipId());
	}

	@Test
	void animaElPlaneoConElytras() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState gliding = new MotionState(false, false, false, false, false, false, false, false, false,
				0.3f, -0.2f, 120.0f, 1.0f, 300, 0.0f, 0.0f, true, 1.0f);

		for (int i = 0; i < 20; i++) {
			engine.update(gliding, SETTINGS, FRAME);
		}

		assertEquals(MotionClips.ELYTRA, engine.currentClipId());
		assertNull(engine.oneShotClipId());
		assertTrue(Math.abs(engine.elytraLean()) > 0.1f);
		assertTrue(Math.abs(engine.pose().yaw(Bone.HEAD)) > 0.1f);
	}

	@Test
	void girarQuietoAnimaElCuerpoYLosPasos() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState idle = state(true, false, false, false, 0.0f, 0.0f);
		MotionState turning = stateTurning(0.0f, 0.0f, 200.0f);

		engine.update(idle, SETTINGS, FRAME);
		boolean legsMoved = false;
		for (int i = 0; i < 30; i++) {
			engine.update(turning, SETTINGS, FRAME);
			if (Math.abs(engine.pose().pitch(Bone.RIGHT_LEG)) > 0.5f
					|| Math.abs(engine.pose().pitch(Bone.LEFT_LEG)) > 0.5f) {
				legsMoved = true;
			}
		}

		assertTrue(engine.turnTwist() > 0.1f);
		assertTrue(engine.turnStep() > 0.1f);
		assertTrue(Math.abs(engine.pose().yaw(Bone.BODY)) > 0.1f);
		assertTrue(legsMoved);
	}

	@Test
	void laInclinacionDelGiroEsLateral() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 40; i++) {
			engine.update(stateTurning(0.12f, 0.0f, 180.0f), SETTINGS, FRAME);
		}

		assertTrue(engine.turnLean() > 0.0f);
		assertTrue(engine.pose().roll(Bone.BODY) < 0.0f);
		assertTrue(engine.pose().roll(Bone.HEAD) > 0.0f);
	}

	@Test
	void noAnimaMientrasElJugadorMonta() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState riding = new MotionState(true, false, false, false, true, false, false,
				0.2f, 0.0f, 0.0f, 1.0f, 300, 0.0f);

		engine.update(riding, SETTINGS, FRAME);

		assertNull(engine.currentClipId());
		assertTrue(engine.pose().isZero());
	}

	@Test
	void noAplicaInclinacionAlGirarMontado() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState riding = new MotionState(true, false, false, false, true, false, false,
				0.2f, 0.0f, 180.0f, 1.0f, 300, 0.0f);

		for (int i = 0; i < 20; i++) {
			engine.update(riding, SETTINGS, FRAME);
		}

		assertEquals(0.0f, engine.turnLean(), 0.0001f);
		assertTrue(engine.pose().isZero());
	}

	@Test
	void noDisparaSaltoAlSaltarMontado() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState ground = new MotionState(true, false, false, false, true, false, false,
				0.0f, 0.0f, 0.0f, 1.0f, 300, 0.0f);
		MotionState jump = new MotionState(false, false, false, false, true, false, false,
				0.0f, 0.5f, 0.0f, 1.0f, 300, 0.0f);

		engine.update(ground, SETTINGS, FRAME);
		engine.update(jump, SETTINGS, FRAME);

		assertNull(engine.oneShotClipId());
	}

	@Test
	void respetaElClipDesactivado() {
		Set<String> enabled = new HashSet<>(MotionClips.configIds());
		enabled.remove(MotionClips.WALK);
		MotionSettings settings = new MotionSettings(true, true, 1.0f, 1.0f, 0.18f, 48.0f, false,
				enabled, Set.of(MotionCategory.MOVEMENT));
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, false, false, 0.12f, 0.0f), settings, FRAME);

		assertNull(engine.currentClipId());
		assertTrue(engine.pose().isZero());
	}

	@Test
	void respetaLaCategoriaDesactivada() {
		MotionSettings settings = new MotionSettings(true, true, 1.0f, 1.0f, 0.18f, 48.0f, false,
				MotionClips.configIds(), Set.of());
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, false, false, 0.12f, 0.0f), settings, FRAME);

		assertNull(engine.currentClipId());
	}

	@Test
	void laIntensidadCeroAnulaLaPose() {
		MotionSettings settings = new MotionSettings(true, true, 0.0f, 1.0f, 0.18f, 48.0f, false,
				MotionClips.configIds(), Set.of(MotionCategory.MOVEMENT));
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, false, false, 0.12f, 0.0f), settings, FRAME);

		assertTrue(engine.pose().isZero());
	}

	@Test
	void laIntensidadEscalaLaPose() {
		MotionEngine normal = new MotionEngine(MotionClips.defaults());
		MotionEngine doubled = new MotionEngine(MotionClips.defaults());
		MotionSettings twice = new MotionSettings(true, true, 2.0f, 1.0f, 0.18f, 48.0f, false,
				MotionClips.configIds(), Set.of(MotionCategory.MOVEMENT));

		for (int i = 0; i < 30; i++) {
			normal.update(state(true, false, false, false, 0.12f, 0.0f), SETTINGS, FRAME);
			doubled.update(state(true, false, false, false, 0.12f, 0.0f), twice, FRAME);
		}

		assertEquals(normal.pose().yaw(Bone.BODY) * 2.0f,
				doubled.pose().yaw(Bone.BODY), 0.001f);
	}

	@Test
	void noDisparaSaltoAlEmergerDentroDelAgua() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState groundWater = new MotionState(true, true, false, false, false, false, false,
				0.0f, 0.0f, 0.0f, 1.0f, 300, 0.0f);
		MotionState risingWater = new MotionState(false, true, false, false, false, false, false,
				0.0f, 0.4f, 0.0f, 1.0f, 300, 0.0f);

		engine.update(groundWater, SETTINGS, FRAME);
		engine.update(risingWater, SETTINGS, FRAME);

		assertNull(engine.oneShotClipId());
	}

	@Test
	void disparaLaAnimacionDeAterrizajeAlTocarSuelo() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState air = new MotionState(false, false, false, false, false, false, false,
				0.10f, -0.7f, 0.0f, 1.0f, 300, 2.0f);
		MotionState ground = state(true, false, false, false, 0.10f, 0.0f);

		engine.update(air, SETTINGS, FRAME);
		engine.update(air, SETTINGS, FRAME);
		engine.update(ground, SETTINGS, FRAME);

		assertEquals(MotionClips.LAND, engine.oneShotClipId());
	}

	@Test
	void disparaLaAnimacionDeSaltoAlDespegar() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState ground = state(true, false, false, false, 0.0f, 0.0f);
		MotionState jump = new MotionState(false, false, false, false, false, false, false,
				0.10f, 0.5f, 0.0f, 1.0f, 300, 0.0f);

		engine.update(ground, SETTINGS, FRAME);
		engine.update(jump, SETTINGS, FRAME);

		assertEquals(MotionClips.JUMP, engine.oneShotClipId());
	}

	@Test
	void completaLaTransicionEntreClips() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState walking = state(true, false, false, false, 0.12f, 0.0f);
		MotionState idle = state(true, false, false, false, 0.0f, 0.0f);

		engine.update(walking, SETTINGS, FRAME);
		engine.update(idle, SETTINGS, FRAME);
		assertTrue(engine.isTransitioning());

		for (int i = 0; i < 20; i++) {
			engine.update(idle, SETTINGS, FRAME);
		}

		assertFalse(engine.isTransitioning());
		assertEquals(MotionClips.IDLE, engine.currentClipId());
	}

	@Test
	void frenaConInerciaTrasCorrer() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState running = state(true, false, true, false, 0.28f, 0.0f);
		MotionState stopped = state(true, false, false, false, 0.0f, 0.0f);

		engine.update(running, SETTINGS, FRAME);
		engine.update(running, SETTINGS, FRAME);
		engine.update(stopped, SETTINGS, FRAME);

		assertEquals(MotionClips.BRAKE, engine.oneShotClipId());
		assertEquals(MotionClips.IDLE, engine.currentClipId());
	}

	@Test
	void noFrenaAlPararDesdeUnPasoLento() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState walking = state(true, false, false, false, 0.216f, 0.0f);
		MotionState stopped = state(true, false, false, false, 0.0f, 0.0f);

		engine.update(walking, SETTINGS, FRAME);
		engine.update(walking, SETTINGS, FRAME);
		engine.update(stopped, SETTINGS, FRAME);

		assertNull(engine.oneShotClipId());
	}

	@Test
	void frenaAunqueLaDesaceleracionDureVariosTicks() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState running = state(true, false, true, false, 0.28f, 0.0f);
		MotionState slowing = state(true, false, false, false, 0.12f, 0.0f);
		MotionState stopped = state(true, false, false, false, 0.0f, 0.0f);

		engine.update(running, SETTINGS, FRAME);
		for (int i = 0; i < 12; i++) {
			engine.update(slowing, SETTINGS, FRAME);
		}
		engine.update(stopped, SETTINGS, FRAME);

		assertEquals(MotionClips.BRAKE, engine.oneShotClipId());
	}

	@Test
	void trepaYMiraHaciaArribaAlSubir() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(stateClimbing(0.3f), SETTINGS, FRAME);

		assertEquals(MotionClips.CLIMB, engine.currentClipId());
		assertTrue(engine.pose().pitch(Bone.HEAD) < -1.0f);
	}

	@Test
	void trepaYMiraHaciaAbajoAlBajar() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(stateClimbing(-0.3f), SETTINGS, FRAME);

		assertEquals(MotionClips.CLIMB, engine.currentClipId());
		assertTrue(engine.pose().pitch(Bone.HEAD) > 1.0f);
	}

	@Test
	void gateaPorElSuelo() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(stateCrawling(0.10f), SETTINGS, FRAME);

		assertEquals(MotionClips.CRAWL, engine.currentClipId());
	}

	@Test
	void alEntrarAlAguaSeProduceUnaSacudidaYUnaTransicionLarga() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState ground = state(true, false, false, false, 0.0f, 0.0f);
		MotionState water = new MotionState(false, true, false, false, false, false, false, false, false,
				0.0f, -0.1f, 0.0f, 1.0f, 300, 0.0f, 0.0f, false, 1.0f);

		engine.update(ground, SETTINGS, FRAME);
		engine.update(water, SETTINGS, FRAME);
		assertTrue(engine.waterShake() > 0.0f);

		for (int i = 0; i < 15; i++) {
			engine.update(water, SETTINGS, FRAME);
		}

		assertTrue(engine.isTransitioning());
	}

	@Test
	void laSacudidaDelAguaSeApagaSola() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState ground = state(true, false, false, false, 0.0f, 0.0f);
		MotionState water = new MotionState(false, true, false, false, false, false, false, false, false,
				0.0f, -0.1f, 0.0f, 1.0f, 300, 0.0f, 0.0f, false, 1.0f);

		engine.update(ground, SETTINGS, FRAME);
		engine.update(water, SETTINGS, FRAME);
		for (int i = 0; i < 120; i++) {
			engine.update(water, SETTINGS, FRAME);
		}

		assertEquals(0.0f, engine.waterShake(), 0.01f);
	}

	private static MotionState stateClimbing(float verticalVelocity) {
		return new MotionState(false, false, false, false, false, false, false, false, false,
				0.0f, verticalVelocity, 0.0f, 1.0f, 300, 0.0f, 0.0f, false, 1.0f, true, false);
	}

	private static MotionState stateCrawling(float horizontalSpeed) {
		return new MotionState(true, false, false, false, false, false, false, false, false,
				horizontalSpeed, 0.0f, 0.0f, 1.0f, 300, 0.0f, 0.0f, false, 1.0f, false, true);
	}

	@Test
	void seReiniciaSinEstadoPrevio() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state(true, false, false, false, 0.12f, 0.0f), SETTINGS, FRAME);
		engine.reset();

		assertNull(engine.currentClipId());
		assertTrue(engine.pose().isZero());
	}

	private static MotionState state(boolean onGround, boolean inWater, boolean sprinting, boolean sneaking,
			float horizontalSpeed, float verticalVelocity) {
		return state(onGround, inWater, sprinting, sneaking, horizontalSpeed, verticalVelocity, 0.0f);
	}

	private static MotionState state(boolean onGround, boolean inWater, boolean sprinting, boolean sneaking,
			float horizontalSpeed, float verticalVelocity, float walkPhase) {
		return new MotionState(onGround, inWater, sprinting, sneaking, false, false, false,
				horizontalSpeed, verticalVelocity, 0.0f, 1.0f, 300, 0.0f, walkPhase);
	}

	private static MotionState stateWithGait(boolean onGround, float horizontalSpeed, float walkPhase,
			float gaitAmount) {
		return new MotionState(onGround, false, false, false, false, false, false, false, false,
				horizontalSpeed, 0.0f, 0.0f, 1.0f, 300, 0.0f, walkPhase, false, gaitAmount);
	}

	private static MotionState stateTurning(float horizontalSpeed, float walkPhase, float turnRate) {
		return new MotionState(true, false, false, false, false, false, false, false, false,
				horizontalSpeed, 0.0f, turnRate, 1.0f, 300, 0.0f, walkPhase, false, 1.0f);
	}
}
