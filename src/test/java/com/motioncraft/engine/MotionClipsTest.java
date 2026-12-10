package com.motioncraft.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class MotionClipsTest {
	@Test
	void incluyeLasAnimacionesAcuaticasYLasNuevasCapas() {
		assertTrue(MotionClips.defaults().containsKey(MotionClips.FLOAT));
		assertTrue(MotionClips.defaults().containsKey(MotionClips.SWIM_SURFACE));
		assertTrue(MotionClips.defaults().containsKey(MotionClips.SWIM_UNDER));
		assertTrue(MotionClips.defaults().containsKey(MotionClips.CLIMB));
		assertTrue(MotionClips.defaults().containsKey(MotionClips.CRAWL));
		assertTrue(MotionClips.defaults().containsKey(MotionClips.ELYTRA));
		assertTrue(MotionClips.defaults().containsKey(MotionClips.BRAKE));
		assertTrue(MotionClips.configIds().contains(MotionClips.CAPE));
		assertTrue(MotionClips.configIds().contains(MotionClips.TURN));
	}

	@Test
	void losClipsCiclicosCierranEnElMismoPunto() {
		for (AnimationClip clip : MotionClips.defaults().values()) {
			if (!clip.loop()) {
				continue;
			}
			List<Keyframe> keyframes = clip.keyframes();
			Pose first = keyframes.get(0).pose();
			Pose last = keyframes.get(keyframes.size() - 1).pose();

			for (Bone bone : Bone.values()) {
				assertEquals(first.pitch(bone), last.pitch(bone), 0.0001f, clip.id() + " pitch " + bone);
				assertEquals(first.yaw(bone), last.yaw(bone), 0.0001f, clip.id() + " yaw " + bone);
				assertEquals(first.roll(bone), last.roll(bone), 0.0001f, clip.id() + " roll " + bone);
			}
			assertEquals(first.offsetX(), last.offsetX(), 0.0001f, clip.id() + " offsetX");
			assertEquals(first.offsetY(), last.offsetY(), 0.0001f, clip.id() + " offsetY");
			assertEquals(first.offsetZ(), last.offsetZ(), 0.0001f, clip.id() + " offsetZ");
		}
	}

	@Test
	void elReposoMueveLaMirada() {
		AnimationClip idle = MotionClips.defaults().get(MotionClips.IDLE);
		float min = Float.MAX_VALUE;
		float max = -Float.MAX_VALUE;
		for (int i = 0; i < 200; i++) {
			float yaw = idle.sample(idle.duration() * i / 200.0).yaw(Bone.HEAD);
			min = Math.min(min, yaw);
			max = Math.max(max, yaw);
		}

		assertTrue(max - min > 4.0f, "la mirada del reposo debe recorrer el entorno");
	}

	@Test
	void elPedaleoDeFlotarNoEsSimetrico() {
		AnimationClip floatClip = MotionClips.defaults().get(MotionClips.FLOAT);
		float difference = Math.abs(floatClip.sample(0.0).pitch(Bone.RIGHT_ARM)
				- floatClip.sample(0.0).pitch(Bone.LEFT_ARM));

		assertTrue(difference > 0.5f, "los brazos deben ir desfasados al flotar");
	}

	@Test
	void elAterrizajeHundeYRebotaElModelo() {
		AnimationClip land = MotionClips.defaults().get(MotionClips.LAND);
		float impact = land.sample(0.08f).offsetY();
		float rebound = land.sample(0.18f).offsetY();

		assertTrue(impact > 0.8f, "el cuerpo debe hundirse en el impacto");
		assertTrue(rebound < impact, "después del impacto debe rebotar hacia arriba");
	}

	@Test
	void elFrenadoTieneUnGestoDeInercia() {
		AnimationClip brake = MotionClips.defaults().get(MotionClips.BRAKE);
		float forward = brake.sample(0.10f).pitch(Bone.BODY);
		float settle = brake.sample(0.22f).pitch(Bone.BODY);

		assertTrue(forward > 1.0f, "el torso debe irse hacia delante al frenar");
		assertTrue(settle < forward, "después debe recuperar la vertical");
	}

	@Test
	void elSaltoEstiraElModeloHaciaArriba() {
		AnimationClip jump = MotionClips.defaults().get(MotionClips.JUMP);

		assertTrue(jump.sample(0.10f).offsetY() < 0.0f);
	}

	@Test
	void losCuatroEmotesDuranTresSegundos() {
		List<String> emotes = List.of(
				MotionClips.EMOTE_WAVE, MotionClips.EMOTE_CLAP,
				MotionClips.EMOTE_ANGRY, MotionClips.EMOTE_CELEBRATE);

		for (String id : emotes) {
			AnimationClip clip = MotionClips.defaults().get(id);
			assertNotNull(clip, "falta el emote " + id);
			assertEquals(3.0f, clip.duration(), 0.0001f, id);
			assertFalse(clip.loop(), id);
		}
	}

	@Test
	void elSaludoSubeElBrazoPorEncimaDeLaCabeza() {
		AnimationClip clip = MotionClips.defaults().get(MotionClips.EMOTE_WAVE);

		assertNotNull(clip, "falta el saludo");
		float lowest = Float.MAX_VALUE;
		for (Keyframe keyframe : clip.keyframes()) {
			lowest = Math.min(lowest, keyframe.pose().pitch(Bone.RIGHT_ARM));
		}

		assertTrue(lowest <= -140.0f,
				"la mano debe quedar por encima de la cabeza (pitch <= -140), mínimo " + lowest);
		float swingMax = -Float.MAX_VALUE;
		float swingMin = Float.MAX_VALUE;
		for (Keyframe keyframe : clip.keyframes()) {
			Pose pose = keyframe.pose();

			if (pose.pitch(Bone.RIGHT_ARM) > -100.0f) {
				continue;
			}
			swingMax = Math.max(swingMax, pose.roll(Bone.RIGHT_ARM));
			swingMin = Math.min(swingMin, pose.roll(Bone.RIGHT_ARM));
		}
		assertTrue(swingMax - swingMin > 20.0f, "la mano debe oscilar al saludar");
		assertTrue(swingMax < -5.0f,
				"el brazo debe quedar separado de la cabeza, máximo " + swingMax);
	}

	@Test
	void elAplausoJuntaLasPalmasDelanteDelPecho() {
		AnimationClip clip = MotionClips.defaults().get(MotionClips.EMOTE_CLAP);

		assertNotNull(clip, "faltan los aplausos");
		for (float time : new float[] {0.30f, 0.54f, 0.78f, 1.02f, 1.26f, 1.50f, 1.74f, 1.98f}) {
			Pose pose = clip.sample(time);

			assertTrue(pose.pitch(Bone.RIGHT_ARM) <= -60.0f,
					"el brazo derecho debe apuntar al frente en " + time);
			assertTrue(pose.pitch(Bone.LEFT_ARM) <= -60.0f,
					"el brazo izquierdo debe apuntar al frente en " + time);
			assertTrue(pose.yaw(Bone.RIGHT_ARM) <= -25.0f,
					"el brazo derecho debe ir hacia el centro en " + time);
			assertTrue(pose.yaw(Bone.LEFT_ARM) >= 25.0f,
					"el brazo izquierdo debe ir hacia el centro en " + time);
		}
	}

	@Test
	void losNuevosClipsExistenYSeRepitenCuandoToca() {
		assertNotNull(MotionClips.defaults().get(MotionClips.CONTAINER_OPEN), "falta abrir contenedor");
		assertNotNull(MotionClips.defaults().get(MotionClips.MACE_LAND), "falta el impacto de maza");
		assertNotNull(MotionClips.defaults().get(MotionClips.HUNGER_PANG), "falta la punzada de hambre");

		for (String id : List.of(MotionClips.STATUS_NAUSEA, MotionClips.STATUS_POISON,
				MotionClips.STATUS_WEAK)) {
			AnimationClip clip = MotionClips.defaults().get(id);
			assertNotNull(clip, "falta el estado " + id);
			assertTrue(clip.loop(), id + " debe repetirse mientras dure el efecto");
			assertTrue(clip.duration() >= 2.5f, id + " se repite demasiado rápido");
		}
	}

	@Test
	void laCelebracionSubeLosDosBrazosPorEncimaDeLaCabeza() {
		AnimationClip clip = MotionClips.defaults().get(MotionClips.EMOTE_CELEBRATE);

		assertNotNull(clip, "falta la celebración");
		float highestRight = Float.MAX_VALUE;
		float highestLeft = Float.MAX_VALUE;
		for (Keyframe keyframe : clip.keyframes()) {
			highestRight = Math.min(highestRight, keyframe.pose().pitch(Bone.RIGHT_ARM));
			highestLeft = Math.min(highestLeft, keyframe.pose().pitch(Bone.LEFT_ARM));
		}

		assertTrue(highestRight <= -140.0f,
				"el brazo derecho debe subir de verdad, mínimo " + highestRight);
		assertTrue(highestLeft <= -140.0f,
				"el brazo izquierdo debe subir de verdad, mínimo " + highestLeft);
		Pose up = null;
		for (Keyframe keyframe : clip.keyframes()) {
			if (up == null || keyframe.pose().pitch(Bone.RIGHT_ARM) < up.pitch(Bone.RIGHT_ARM)) {
				up = keyframe.pose();
			}
		}
		assertTrue(up.roll(Bone.RIGHT_ARM) < -20.0f && up.roll(Bone.LEFT_ARM) > 20.0f,
				"los brazos deben abrirse en V, no juntarse como un aplauso");
		assertTrue(up.yaw(Bone.RIGHT_ARM) > 0.0f && up.yaw(Bone.LEFT_ARM) < 0.0f,
				"el yaw debe separar las manos del centro");
	}

	@Test
	void elContenedorInclinaElCuerpoHaciaDelante() {
		AnimationClip clip = MotionClips.defaults().get(MotionClips.CONTAINER_OPEN);

		assertNotNull(clip, "falta abrir contenedor");
		assertTrue(clip.sample(clip.duration() * 0.38f).pitch(Bone.BODY) > 8.0f,
				"el torso debe inclinarse hacia el contenedor");
		assertTrue(clip.sample(clip.duration()).pitch(Bone.BODY) < 5.0f,
				"el gesto debe volver casi al reposo");
	}

	@Test
	void elAterrizajeDeElytraHundeElCuerpo() {
		AnimationClip clip = MotionClips.defaults().get(MotionClips.ELYTRA_LAND);

		assertNotNull(clip, "falta el aterrizaje de elytra");
		assertTrue(clip.sample(0.14f).offsetY() > 0.5f, "el impacto debe hundir el modelo");
		assertTrue(clip.sample(0.85f).offsetY() > -0.01f, "el gesto debe terminar en reposo");
	}

	@Test
	void elEncoqueDelArcoMueveLaManoLibre() {
		AnimationClip clip = MotionClips.defaults().get(MotionClips.BOW_DRAW);

		assertNotNull(clip, "falta el encoque del arco");
		assertTrue(Math.abs(clip.sample(0.12f).pitch(Bone.LEFT_ARM)) > 5.0f,
				"la mano libre debe buscar la cuerda");
		assertEquals(0.0f, clip.sample(0.45f).pitch(Bone.LEFT_ARM), 0.001f);
	}

	@Test
	void cadaArmaTieneSuClipDeInspeccion() {
		List<String> inspections = List.of(
				MotionClips.INSPECT_SWORD, MotionClips.INSPECT_PICKAXE,
				MotionClips.INSPECT_SPEAR, MotionClips.INSPECT_MACE);

		for (String id : inspections) {
			AnimationClip clip = MotionClips.defaults().get(id);
			assertNotNull(clip, "falta la inspección " + id);
			assertTrue(clip.duration() >= 2.0f, id + " es demasiado corta");
			assertTrue(Math.abs(clip.sample(clip.duration() * 0.4f).pitch(Bone.RIGHT_ARM)) > 20.0f,
					id + " no sube el objeto a la altura de los ojos");
		}
	}

	@Test
	void lasPosturasDeArmasSonDiscretas() {
		List<String> stances = List.of(
				MotionClips.TOOL_SWORD, MotionClips.TOOL_AXE, MotionClips.TOOL_PICKAXE,
				MotionClips.TOOL_SHOVEL, MotionClips.TOOL_HOE, MotionClips.TOOL_MACE,
				MotionClips.TOOL_BOW, MotionClips.TOOL_CROSSBOW, MotionClips.TOOL_TRIDENT,
				MotionClips.TOOL_SPEAR, MotionClips.TOOL_SHIELD, MotionClips.TOOL_SPYGLASS,
				MotionClips.TOOL_BRUSH, MotionClips.TOOL_FISHING_ROD, MotionClips.TOOL_HORN,
				MotionClips.TOOL_TORCH, MotionClips.TOOL_MAP, MotionClips.TOOL_COMPASS,
				MotionClips.TOOL_CLOCK, MotionClips.TOOL_SHEARS, MotionClips.TOOL_FLINT_AND_STEEL);

		for (String id : stances) {
			AnimationClip clip = MotionClips.defaults().get(id);
			assertNotNull(clip, "falta la postura " + id);
			for (Keyframe keyframe : clip.keyframes()) {
				Pose pose = keyframe.pose();
				assertTrue(Math.abs(pose.pitch(Bone.RIGHT_ARM)) <= 10.0f, id + " dobla demasiado el brazo");
				assertTrue(Math.abs(pose.roll(Bone.RIGHT_ARM)) <= 6.0f, id + " inclina demasiado el brazo");
				assertTrue(Math.abs(pose.pitch(Bone.LEFT_ARM)) <= 6.0f, id + " dobla demasiado el brazo izquierdo");
			}
		}
	}

	@Test
	void lasPosesDeApuntarDejanMandarAlBrazoVanilla() {
		List<String> holds = List.of(
				MotionClips.BOW, MotionClips.CROSSBOW_CHARGE, MotionClips.TRIDENT_CHARGE,
				MotionClips.SPEAR);

		for (String id : holds) {
			AnimationClip clip = MotionClips.defaults().get(id);
			assertNotNull(clip, "falta la pose " + id);
			for (Keyframe keyframe : clip.keyframes()) {
				assertEquals(0.0f, keyframe.pose().pitch(Bone.RIGHT_ARM), 0.001f, id);
				assertEquals(0.0f, keyframe.pose().pitch(Bone.LEFT_ARM), 0.001f, id);
			}
		}
	}
}
