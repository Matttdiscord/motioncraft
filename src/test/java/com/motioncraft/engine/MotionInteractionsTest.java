package com.motioncraft.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class MotionInteractionsTest {
	private static final double FRAME = 1.0 / 60.0;
	private static final MotionSettings ALL = new MotionSettings(true, true, 1.0f, 1.0f, 0.18f, 48.0f,
			false, MotionClips.configIds(), EnumSet.allOf(MotionCategory.class));

	@Test
	void comerMantieneLaCapaDeComida() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 30; i++) {
			engine.update(state().action(MotionAction.EAT).actionProgress(0.4f).build(), ALL, FRAME);
		}

		assertEquals(MotionClips.EAT, engine.actionClipId());
		assertTrue(engine.actionWeight() > 0.5f);
	}

	@Test
	void minarMantieneLaCapaYFrenaLaLocomocion() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 30; i++) {
			engine.update(state().horizontalSpeed(0.2f).action(MotionAction.MINE).build(), ALL, FRAME);
		}

		assertEquals(MotionClips.MINE, engine.actionClipId());
		assertTrue(engine.actionWeight() > 0.5f);
		assertEquals(MotionClips.WALK, engine.currentClipId());
	}

	@Test
	void colocarBloqueDisparaElGestoCorto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().build(), ALL, FRAME);
		engine.update(state().action(MotionAction.PLACE).build(), ALL, FRAME);

		assertEquals(MotionClips.PLACE, engine.oneShotClipId());
		assertNull(engine.actionClipId());
	}

	@Test
	void atacarDisparaElGestoAlReiniciarseElGolpe() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().action(MotionAction.ATTACK).swingProgress(0.8f).build(), ALL, FRAME);
		engine.update(state().action(MotionAction.ATTACK).swingProgress(0.1f).build(), ALL, FRAME);

		assertEquals(MotionClips.ATTACK, engine.oneShotClipId());
	}

	@Test
	void soltarElArcoDisparaElGestoDeDisparo() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().action(MotionAction.BOW).actionProgress(0.9f).build(), ALL, FRAME);
		engine.update(state().build(), ALL, FRAME);

		assertEquals(MotionClips.BOW_SHOOT, engine.oneShotClipId());
	}

	@Test
	void laMazaDisparaElGolpeDescendente() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().action(MotionAction.MACE_SMASH).swingProgress(0.8f).build(), ALL, FRAME);
		engine.update(state().action(MotionAction.MACE_SMASH).swingProgress(0.1f).build(), ALL, FRAME);

		assertEquals(MotionClips.MACE_SMASH, engine.oneShotClipId());
	}

	@Test
	void laLanzaDisparaLaEstocada() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().action(MotionAction.SPEAR_THRUST).swingProgress(0.8f).build(), ALL, FRAME);
		engine.update(state().action(MotionAction.SPEAR_THRUST).swingProgress(0.1f).build(), ALL, FRAME);

		assertEquals(MotionClips.SPEAR_THRUST, engine.oneShotClipId());
	}

	@Test
	void sostenerUnaEspadaAplicaSuPostura() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 30; i++) {
			engine.update(state().tool(ToolKind.SWORD).build(), ALL, FRAME);
		}

		assertEquals(MotionClips.TOOL_SWORD, engine.equipmentClipId());
		assertTrue(engine.equipmentWeight() > 0.5f);
	}

	@Test
	void sostenerUnaLanzaAplicaSuPostura() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 30; i++) {
			engine.update(state().tool(ToolKind.SPEAR).build(), ALL, FRAME);
		}

		assertEquals(MotionClips.TOOL_SPEAR, engine.equipmentClipId());
	}

	@Test
	void sostenerUnRelojAplicaSuPostura() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 30; i++) {
			engine.update(state().tool(ToolKind.CLOCK).build(), ALL, FRAME);
		}

		assertEquals(MotionClips.TOOL_CLOCK, engine.equipmentClipId());
	}

	@Test
	void elEquipamientoNoTapaUnaAccionEnCurso() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 20; i++) {
			engine.update(state().tool(ToolKind.SWORD).action(MotionAction.EAT).build(), ALL, FRAME);
		}

		assertNull(engine.equipmentClipId());
	}

	@Test
	void elAmbienteApareceTrasUnReposoLargo() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 200; i++) {
			engine.update(state().build(), ALL, FRAME);
		}

		assertNotNull(engine.ambientClipId());
	}

	@Test
	void elAmbienteRespetaLaCategoriaDesactivada() {
		MotionSettings movementOnly = new MotionSettings(true, true, 1.0f, 1.0f, 0.18f, 48.0f, false,
				MotionClips.configIds(), Set.of(MotionCategory.MOVEMENT));
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 200; i++) {
			engine.update(state().build(), movementOnly, FRAME);
		}

		assertNull(engine.ambientClipId());
	}

	@Test
	void elFuegoTienePrioridadSobreElReposo() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().onFire(true).build(), ALL, FRAME);

		assertEquals(MotionClips.AMBIENT_PANIC_FIRE, engine.ambientClipId());
	}

	@Test
	void dormirActivaLaRespiracionLenta() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 20; i++) {
			engine.update(state().sleeping(true).build(), ALL, FRAME);
		}

		assertEquals(MotionClips.AMBIENT_SLEEP, engine.ambientClipId());
		assertNull(engine.currentClipId());
	}

	@Test
	void lasCategoriasIncluyenSusClips() {
		assertTrue(MotionClips.configIds(MotionCategory.MOVEMENT).contains(MotionClips.TURN));
		assertTrue(MotionClips.configIds(MotionCategory.MOVEMENT).contains(MotionClips.CAPE));
		assertTrue(MotionClips.configIds(MotionCategory.INTERACTION).contains(MotionClips.BOW));
		assertTrue(MotionClips.configIds(MotionCategory.INTERACTION).contains(MotionClips.BOW_SHOOT));
		assertTrue(MotionClips.configIds(MotionCategory.INTERACTION).contains(MotionClips.MACE_SMASH));
		assertTrue(MotionClips.configIds(MotionCategory.EQUIPMENT).contains(MotionClips.TOOL_PICKAXE));
		assertTrue(MotionClips.configIds(MotionCategory.EQUIPMENT).contains(MotionClips.TOOL_CLOCK));
		assertTrue(MotionClips.configIds(MotionCategory.ENVIRONMENT).contains(MotionClips.AMBIENT_YAWN));
	}

	@Test
	void elGolpeFrontalReaccionaHaciaAtras() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().hurtAmount(0.8f).hurtForward(-1.0f).build(), ALL, FRAME);

		assertEquals(MotionClips.HURT_FRONT, engine.reactionClipId());
		assertTrue(engine.reactionWeight() > 0.0f);
	}

	@Test
	void elGolpePorLaEspaldaEmpujaHaciaDelante() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().hurtAmount(0.8f).hurtForward(1.0f).build(), ALL, FRAME);

		assertEquals(MotionClips.HURT_BACK, engine.reactionClipId());
	}

	@Test
	void elGolpeLateralSeReflejaSegunElLado() {
		MotionEngine left = new MotionEngine(MotionClips.defaults());
		MotionEngine right = new MotionEngine(MotionClips.defaults());
		MotionState hitFromLeft = state().hurtAmount(1.0f).hurtSide(1.0f).build();
		MotionState hitFromRight = state().hurtAmount(1.0f).hurtSide(-1.0f).build();

		left.update(hitFromLeft, ALL, FRAME);
		right.update(hitFromRight, ALL, FRAME);

		assertEquals(MotionClips.HURT_SIDE, left.reactionClipId());
		assertEquals(MotionClips.HURT_SIDE, right.reactionClipId());
		float leftRoll = left.pose().roll(Bone.BODY);
		float rightRoll = right.pose().roll(Bone.BODY);
		assertTrue(Math.abs(leftRoll - rightRoll) > 0.5f);
	}

	@Test
	void bloquearConEscudoUsaElImpactoDeEscudo() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().action(MotionAction.BLOCK).hurtAmount(0.7f).hurtForward(-1.0f).build(),
				ALL, FRAME);

		assertEquals(MotionClips.SHIELD_HIT, engine.reactionClipId());
	}

	@Test
	void unImpactoMuyFuerteProvocaLaReaccionDeExplosion() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().hurtAmount(0.9f).hurtImpact(0.9f).build(), ALL, FRAME);

		assertEquals(MotionClips.EXPLOSION_GUARD, engine.reactionClipId());
	}

	@Test
	void elAtaqueCriticoDisparaSuPropioGesto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().action(MotionAction.ATTACK_CRIT).swingProgress(0.8f).build(), ALL, FRAME);
		engine.update(state().action(MotionAction.ATTACK_CRIT).swingProgress(0.1f).build(), ALL, FRAME);

		assertEquals(MotionClips.ATTACK_CRIT, engine.oneShotClipId());
	}

	@Test
	void elBarridoConEspadaDisparaSuPropioGesto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().action(MotionAction.ATTACK_SWEEP).swingProgress(0.8f).build(), ALL, FRAME);
		engine.update(state().action(MotionAction.ATTACK_SWEEP).swingProgress(0.1f).build(), ALL, FRAME);

		assertEquals(MotionClips.ATTACK_SWEEP, engine.oneShotClipId());
	}

	@Test
	void laMazaEnCaidaPreparaElGolpeDescendente() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 30; i++) {
			engine.update(state().tool(ToolKind.MACE).onGround(false).verticalVelocity(-0.6f).build(),
					ALL, FRAME);
		}

		assertEquals(MotionClips.MACE_READY, engine.equipmentClipId());
	}

	@Test
	void unEmoteManualDisparaSuGesto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().build(), ALL, FRAME);
		engine.update(state().emote(Emote.WAVE).build(), ALL, FRAME);

		assertEquals(MotionClips.EMOTE_WAVE, engine.oneShotClipId());
	}

	@Test
	void todosLosEmotesTienenUnClipPropio() {
		for (Emote emote : Emote.values()) {
			if (emote == Emote.NONE) {
				continue;
			}
			MotionEngine engine = new MotionEngine(MotionClips.defaults());
			engine.update(state().build(), ALL, FRAME);
			engine.update(state().emote(emote).build(), ALL, FRAME);

			String clip = engine.oneShotClipId();
			assertNotNull(clip, "el emote " + emote + " no disparó ningún clip");
			assertTrue(clip.startsWith("emote_"), "clip inesperado para " + emote + ": " + clip);
			assertTrue(engine.emotePlaying(), "el motor no marcó el emote como activo");
		}
	}

	@Test
	void cancelarElEmoteNoTocaOtrosGestos() {
		MotionEngine emoteEngine = new MotionEngine(MotionClips.defaults());
		emoteEngine.update(state().build(), ALL, FRAME);
		emoteEngine.update(state().emote(Emote.CLAP).build(), ALL, FRAME);

		assertTrue(emoteEngine.emotePlaying());
		assertTrue(emoteEngine.cancelEmote());
		assertFalse(emoteEngine.emotePlaying());
		assertNull(emoteEngine.oneShotClipId());

		MotionEngine attackEngine = new MotionEngine(MotionClips.defaults());
		attackEngine.update(state().action(MotionAction.ATTACK).swingProgress(0.8f).build(), ALL, FRAME);
		attackEngine.update(state().action(MotionAction.ATTACK).swingProgress(0.1f).build(), ALL, FRAME);

		assertEquals(MotionClips.ATTACK, attackEngine.oneShotClipId());
		assertFalse(attackEngine.cancelEmote());
		assertEquals(MotionClips.ATTACK, attackEngine.oneShotClipId());
	}

	@Test
	void laLluviaApuntaAlAmbienteDeCubrirse() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		runUntilAmbient(engine, state().raining(true).build(), MotionClips.AMBIENT_RAIN);

		assertEquals(MotionClips.AMBIENT_RAIN, engine.ambientClipId());
	}

	@Test
	void elCalorApuntaAlAmbienteDeAbanicarse() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		runUntilAmbient(engine, state().hot(true).build(), MotionClips.AMBIENT_HEAT);

		assertEquals(MotionClips.AMBIENT_HEAT, engine.ambientClipId());
	}

	@Test
	void laVidaBajaApuntaAlAmbienteDeDolor() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		runUntilAmbient(engine, state().healthRatio(0.2f).build(), MotionClips.AMBIENT_LOW_HEALTH);

		assertEquals(MotionClips.AMBIENT_LOW_HEALTH, engine.ambientClipId());
	}

	@Test
	void elHambreApuntaAlAmbienteDeEstomago() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		runUntilAmbient(engine, state().hungry(true).build(), MotionClips.AMBIENT_HUNGRY);

		assertEquals(MotionClips.AMBIENT_HUNGRY, engine.ambientClipId());
	}

	@Test
	void losGestosRepetidosVaríanDentroDelDiezPorCiento() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().action(MotionAction.ATTACK).swingProgress(0.8f).build(), ALL, FRAME);
		engine.update(state().action(MotionAction.ATTACK).swingProgress(0.1f).build(), ALL, FRAME);
		assertTrue(Math.abs(engine.oneShotVariation()) <= 0.1f);

		for (int i = 0; i < 10; i++) {
			engine.update(state().action(MotionAction.MINE).build(), ALL, FRAME);
		}
		assertTrue(Math.abs(engine.actionVariation()) <= 0.1f);
	}

	@Test
	void elArcoDisparaElEncoqueAlEmpezarATensar() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().build(), ALL, FRAME);
		engine.update(state().action(MotionAction.BOW).actionProgress(0.1f).build(), ALL, FRAME);

		assertEquals(MotionClips.BOW_DRAW, engine.oneShotClipId());
	}

	@Test
	void elSaludoLlegaAlMotorSinRecortarElBrazo() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().build(), ALL, FRAME);
		for (int i = 0; i < 20; i++) {
			engine.update(state().emote(Emote.WAVE).build(), ALL, FRAME);
		}

		assertTrue(engine.pose().pitch(Bone.RIGHT_ARM) < -100.0f,
				"la pose final debe superar los 75° y apuntar hacia arriba, fue "
						+ engine.pose().pitch(Bone.RIGHT_ARM));
	}

	@Test
	void aterrizarTrasPlanearDisparaSuPropioGesto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().gliding(true).onGround(false).fallDistance(4.0f).build(), ALL, FRAME);
		engine.update(state().gliding(false).onGround(true).build(), ALL, FRAME);

		assertEquals(MotionClips.ELYTRA_LAND, engine.oneShotClipId());
	}

	@Test
	void elPlaneoInclinaElCuerpoAlGirar() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState turning = state().gliding(true).onGround(false).turnRate(120.0f).build();

		for (int i = 0; i < 30; i++) {
			engine.update(turning, ALL, FRAME);
		}

		assertTrue(engine.elytraLean() > 1.0f, "el cuerpo debe entrar en la curva");
	}

	@Test
	void elPlaneoBajaLaCabezaAlPicar() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState diving = state().gliding(true).onGround(false).verticalVelocity(-0.8f).build();

		for (int i = 0; i < 30; i++) {
			engine.update(diving, ALL, FRAME);
		}

		assertTrue(engine.elytraPitch() > 5.0f, "en picado la cabeza debe mirar hacia delante");
	}

	@Test
	void laInspeccionLlegaTrasUnRatoQuietoConUnArma() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState idleSword = state().tool(ToolKind.SWORD).build();

		for (int i = 0; i < 3000 && engine.inspectClipId() == null; i++) {
			engine.update(idleSword, ALL, FRAME);
		}

		assertEquals(MotionClips.INSPECT_SWORD, engine.inspectClipId());
	}

	@Test
	void sinArmaNoHayInspeccion() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		for (int i = 0; i < 1200; i++) {
			engine.update(state().build(), ALL, FRAME);
		}

		assertNull(engine.inspectClipId());
	}

	@Test
	void moverseCancelaLaInspeccion() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState idleSword = state().tool(ToolKind.SWORD).build();

		for (int i = 0; i < 3000 && engine.inspectClipId() == null; i++) {
			engine.update(idleSword, ALL, FRAME);
		}
		assertNotNull(engine.inspectClipId());
		for (int i = 0; i < 30; i++) {
			engine.update(idleSword, ALL, FRAME);
		}
		float weightBefore = engine.inspectWeight();
		assertTrue(weightBefore > 0.1f);

		for (int i = 0; i < 60; i++) {
			engine.update(state().tool(ToolKind.SWORD).horizontalSpeed(0.4f).build(), ALL, FRAME);
		}

		assertTrue(engine.inspectWeight() < weightBefore, "la inspección debe apagarse al moverse");
	}

	@Test
	void abrirUnContenedorDisparaSuGesto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().build(), ALL, FRAME);
		engine.update(state().action(MotionAction.OPEN_CONTAINER).build(), ALL, FRAME);

		assertEquals(MotionClips.CONTAINER_OPEN, engine.oneShotClipId());
		assertNull(engine.actionClipId());
	}

	@Test
	void elHambreAlCaminarDisparaLaPunzadaConLasManosLibres() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState walkingHungry = state().foodLevel(4).horizontalSpeed(0.12f).build();

		for (int i = 0; i < 1200 && engine.oneShotClipId() == null; i++) {
			engine.update(walkingHungry, ALL, FRAME);
		}

		assertEquals(MotionClips.HUNGER_PANG, engine.oneShotClipId());
	}

	@Test
	void conUnObjetoEnLaManoNoHayPunzadaDeHambre() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState miningHungry = state().foodLevel(4).horizontalSpeed(0.12f)
				.tool(ToolKind.PICKAXE).build();

		for (int i = 0; i < 1200; i++) {
			engine.update(miningHungry, ALL, FRAME);
			assertFalse(MotionClips.HUNGER_PANG.equals(engine.oneShotClipId()),
					"la mano ocupada no debe ir al estómago");
		}
	}

	@Test
	void laNauseaMantieneSuCapaMientrasDureElEfecto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		MotionState nauseous = state().nauseous(true).build();

		for (int i = 0; i < 60; i++) {
			engine.update(nauseous, ALL, FRAME);
		}

		assertEquals(MotionClips.STATUS_NAUSEA, engine.statusClipId());
		assertTrue(engine.statusWeight() > 0.5f, "la capa debe entrar con un fundido");
	}

	@Test
	void elVenenoYLaDebilidadTambienTienenCapa() {
		MotionEngine poisonEngine = new MotionEngine(MotionClips.defaults());
		MotionEngine weakEngine = new MotionEngine(MotionClips.defaults());

		poisonEngine.update(state().poisoned(true).build(), ALL, FRAME);
		weakEngine.update(state().weak(true).build(), ALL, FRAME);

		assertEquals(MotionClips.STATUS_POISON, poisonEngine.statusClipId());
		assertEquals(MotionClips.STATUS_WEAK, weakEngine.statusClipId());
	}

	@Test
	void lasNauseasMandansobreElVeneno() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().nauseous(true).poisoned(true).weak(true).build(), ALL, FRAME);

		assertEquals(MotionClips.STATUS_NAUSEA, engine.statusClipId());
	}

	@Test
	void elEstadoAlteradoSeApagaAlDesaparecerElEfecto() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());
		for (int i = 0; i < 60; i++) {
			engine.update(state().nauseous(true).build(), ALL, FRAME);
		}
		assertTrue(engine.statusWeight() > 0.5f);

		for (int i = 0; i < 300; i++) {
			engine.update(state().build(), ALL, FRAME);
		}

		assertTrue(engine.statusWeight() < 0.01f);
		assertNull(engine.statusClipId());
	}

	@Test
	void aterrizarConLaMazaTrasUnaCaidaAltaDisparaElImpactoPesado() {
		MotionEngine engine = new MotionEngine(MotionClips.defaults());

		engine.update(state().tool(ToolKind.MACE).onGround(false).fallDistance(4.0f)
				.verticalVelocity(-0.8f).build(), ALL, FRAME);
		engine.update(state().tool(ToolKind.MACE).onGround(true).build(), ALL, FRAME);

		assertEquals(MotionClips.MACE_LAND, engine.oneShotClipId());
	}

	private static void runUntilAmbient(MotionEngine engine, MotionState state, String target) {
		for (int i = 0; i < 6000; i++) {
			engine.update(state, ALL, FRAME);
			if (target.equals(engine.ambientClipId())) {
				return;
			}
		}
	}

	private static MotionState.Builder state() {
		return MotionState.builder();
	}
}
