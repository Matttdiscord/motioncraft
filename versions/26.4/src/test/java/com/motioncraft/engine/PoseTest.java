package com.motioncraft.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PoseTest {
	@Test
	void sumaRotaciones() {
		Pose first = Pose.builder().pitch(Bone.HEAD, 5.0f).build();
		Pose second = Pose.builder().pitch(Bone.HEAD, 7.0f).yaw(Bone.BODY, 3.0f).build();

		Pose result = first.add(second);

		assertEquals(12.0f, result.pitch(Bone.HEAD), 0.0001f);
		assertEquals(3.0f, result.yaw(Bone.BODY), 0.0001f);
	}

	@Test
	void escalaYMezcla() {
		Pose pose = Pose.builder().pitch(Bone.BODY, 10.0f).build();

		assertEquals(20.0f, pose.scale(2.0f).pitch(Bone.BODY), 0.0001f);
		assertEquals(5.0f, Pose.ZERO.blend(pose, 0.5f).pitch(Bone.BODY), 0.0001f);
	}

	@Test
	void recortaLaMezclaFueraDeRango() {
		Pose pose = Pose.builder().pitch(Bone.BODY, 10.0f).build();

		assertEquals(0.0f, Pose.ZERO.blend(pose, -1.0f).pitch(Bone.BODY), 0.0001f);
		assertEquals(10.0f, Pose.ZERO.blend(pose, 2.0f).pitch(Bone.BODY), 0.0001f);
	}

	@Test
	void limitaRotacionesExtremas() {
		Pose pose = Pose.builder().pitch(Bone.BODY, 120.0f).roll(Bone.HEAD, -90.0f).build();

		Pose clamped = pose.clamped(75.0f);

		assertEquals(75.0f, clamped.pitch(Bone.BODY), 0.0001f);
		assertEquals(-75.0f, clamped.roll(Bone.HEAD), 0.0001f);
	}

	@Test
	void losBrazosPuedenSenalarHaciaArribaSinLevantarElTorso() {
		Pose pose = Pose.builder()
				.pitch(Bone.RIGHT_ARM, -152.0f)
				.pitch(Bone.LEFT_ARM, -150.0f)
				.pitch(Bone.BODY, 120.0f)
				.build();

		Pose clamped = pose.clampedWithArms(75.0f, 180.0f);

		assertEquals(-152.0f, clamped.pitch(Bone.RIGHT_ARM), 0.0001f);
		assertEquals(-150.0f, clamped.pitch(Bone.LEFT_ARM), 0.0001f);
		assertEquals(75.0f, clamped.pitch(Bone.BODY), 0.0001f);
	}

	@Test
	void laPoseVaciaEsCero() {
		assertTrue(Pose.ZERO.isZero());
		assertFalse(Pose.builder().yaw(Bone.HEAD, 1.0f).build().isZero());
	}

	@Test
	void sumaYEscalaDesplazamientos() {
		Pose first = Pose.builder().offset(0.2f, 0.4f, 0.0f).build();
		Pose second = Pose.builder().offset(0.1f, -0.2f, 0.3f).build();

		Pose result = first.add(second);

		assertEquals(0.3f, result.offsetX(), 0.0001f);
		assertEquals(0.2f, result.offsetY(), 0.0001f);
		assertEquals(0.3f, result.offsetZ(), 0.0001f);
		assertEquals(0.4f, first.scale(2.0f).offsetX(), 0.0001f);
	}

	@Test
	void mezclaYLimitaDesplazamientos() {
		Pose pose = Pose.builder().offset(10.0f, -10.0f, 0.0f).build();

		assertEquals(5.0f, Pose.ZERO.blend(pose, 0.5f).offsetX(), 0.0001f);
		Pose clamped = pose.clamped(75.0f);
		assertEquals(3.0f, clamped.offsetX(), 0.0001f);
		assertEquals(-3.0f, clamped.offsetY(), 0.0001f);
	}

	@Test
	void unDesplazamientoSoloNoEsUnaPoseVacia() {
		assertFalse(Pose.builder().offset(0.0f, 0.1f, 0.0f).build().isZero());
	}

	@Test
	void reflejaLasPosesParaJugadoresZurdos() {
		Pose pose = Pose.builder()
				.pitch(Bone.RIGHT_ARM, 30.0f)
				.roll(Bone.RIGHT_ARM, 12.0f)
				.pitch(Bone.LEFT_ARM, -5.0f)
				.yaw(Bone.BODY, 8.0f)
				.roll(Bone.HEAD, -6.0f)
				.offset(0.4f, 0.0f, 0.0f)
				.build();

		Pose mirrored = pose.mirrored();

		assertEquals(30.0f, mirrored.pitch(Bone.LEFT_ARM), 0.0001f);
		assertEquals(-12.0f, mirrored.roll(Bone.LEFT_ARM), 0.0001f);
		assertEquals(-5.0f, mirrored.pitch(Bone.RIGHT_ARM), 0.0001f);
		assertEquals(-8.0f, mirrored.yaw(Bone.BODY), 0.0001f);
		assertEquals(6.0f, mirrored.roll(Bone.HEAD), 0.0001f);
		assertEquals(-0.4f, mirrored.offsetX(), 0.0001f);
	}

	@Test
	void reflejarDosVecesDevuelveLaPoseOriginal() {
		Pose pose = Pose.builder()
				.pitch(Bone.RIGHT_ARM, 20.0f)
				.roll(Bone.LEFT_ARM, -9.0f)
				.yaw(Bone.HEAD, 4.0f)
				.offset(-0.2f, 0.1f, 0.3f)
				.build();

		Pose roundTrip = pose.mirrored().mirrored();

		assertEquals(pose.pitch(Bone.RIGHT_ARM), roundTrip.pitch(Bone.RIGHT_ARM), 0.0001f);
		assertEquals(pose.roll(Bone.LEFT_ARM), roundTrip.roll(Bone.LEFT_ARM), 0.0001f);
		assertEquals(pose.yaw(Bone.HEAD), roundTrip.yaw(Bone.HEAD), 0.0001f);
		assertEquals(pose.offsetX(), roundTrip.offsetX(), 0.0001f);
	}
}
