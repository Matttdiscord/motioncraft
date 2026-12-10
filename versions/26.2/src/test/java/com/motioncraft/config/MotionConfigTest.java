package com.motioncraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.motioncraft.engine.Emote;
import com.motioncraft.engine.MotionCategory;
import com.motioncraft.engine.MotionClips;

class MotionConfigTest {
	@TempDir
	Path temporaryDirectory;

	@Test
	void losValoresPorDefectoActivanTodasLasCategoriasYLosClips() {
		MotionConfig config = MotionConfig.defaults();

		assertTrue(config.enabled);
		assertTrue(config.firstPerson);
		for (MotionCategory category : MotionCategory.values()) {
			assertTrue(config.categoryEnabled(category), category.key());
		}
		for (String id : MotionClips.configIds()) {
			assertTrue(config.animationEnabled(id), id);
		}
	}

	@Test
	void normalizaValoresFueraDeRango() {
		MotionConfig config = MotionConfig.defaults();
		config.intensity = 9.0f;
		config.speed = -2.0f;
		config.transitionSeconds = 4.0f;
		config.maxDistance = 1.0f;

		config.normalize();

		assertEquals(2.0f, config.intensity, 0.0001f);
		assertEquals(0.25f, config.speed, 0.0001f);
		assertEquals(1.0f, config.transitionSeconds, 0.0001f);
		assertEquals(8.0f, config.maxDistance, 0.0001f);
	}

	@Test
	void rellenaClipsNuevosSinBorrarLosExistentes() {
		MotionConfig config = MotionConfig.defaults();
		config.animations.clear();
		config.animations.put(MotionClips.WALK, false);

		config.normalize();

		assertFalse(config.animationEnabled(MotionClips.WALK));
		assertTrue(config.animationEnabled(MotionClips.IDLE));
	}

	@Test
	void migraLaConfiguracionAntiguaActivandoLasNuevasCategorias() {
		String oldJson = """
				{"schemaVersion":1,"enabled":true,"animations":{},"categories":{
					"movement":true,"interaction":false,"environment":false,"equipment":false}}
				""";

		MotionConfig migrated = MotionConfigIO.fromJson(oldJson);

		assertEquals(MotionConfig.CURRENT_SCHEMA, migrated.schemaVersion);
		for (MotionCategory category : MotionCategory.values()) {
			assertTrue(migrated.categoryEnabled(category), category.key());
		}
	}

	@Test
	void convierteLaConfiguracionEnAjustesDelMotor() {
		MotionConfig config = MotionConfig.defaults();
		config.setAnimationEnabled(MotionClips.RUN, false);
		config.setCategoryEnabled(MotionCategory.MOVEMENT, false);

		assertFalse(config.toSettings().clipEnabled(MotionClips.RUN));
		assertFalse(config.toSettings().categoryEnabled(MotionCategory.MOVEMENT));
	}

	@Test
	void sobreviveAUnViajeDeIdaYVueltaEnJson() {
		MotionConfig config = MotionConfig.defaults();
		config.intensity = 1.35f;
		config.firstPerson = false;
		config.setAnimationEnabled(MotionClips.TURN, false);

		MotionConfig restored = MotionConfigIO.fromJson(MotionConfigIO.toJson(config));

		assertEquals(1.35f, restored.intensity, 0.0001f);
		assertFalse(restored.firstPerson);
		assertFalse(restored.animationEnabled(MotionClips.TURN));
	}

	@Test
	void creaYLeeElArchivoDeConfiguracion() throws IOException {
		Path file = temporaryDirectory.resolve("motioncraft.json");
		MotionConfig config = MotionConfig.defaults();
		config.speed = 1.5f;

		MotionConfigIO.save(file, config);
		MotionConfig loaded = MotionConfigIO.loadOrCreate(file);

		assertTrue(Files.exists(file));
		assertEquals(1.5f, loaded.speed, 0.0001f);
	}

	@Test
	void laRuedaPorDefectoIncluyeTodosLosEmotes() {
		MotionConfig config = MotionConfig.defaults();

		long expected = Arrays.stream(Emote.values())
				.filter(emote -> emote != Emote.NONE)
				.count();
		assertEquals(expected, config.wheelEmotes().size());
		assertFalse(config.wheelEmotes().contains(Emote.NONE));
	}

	@Test
	void laRuedaLimpiaClavesInvalidasYDuplicadas() {
		MotionConfig config = MotionConfig.defaults();
		config.emoteWheel.clear();
		config.emoteWheel.add("wave");
		config.emoteWheel.add("WAVE");
		config.emoteWheel.add("no-existe");
		config.emoteWheel.add("clap");

		config.normalize();

		assertEquals(List.of("wave", "clap"), config.emoteWheel);
	}

	@Test
	void anadeYQuitaEmotesDeLaRueda() {
		MotionConfig config = MotionConfig.defaults();
		Emote emote = Emote.CLAP;

		assertFalse(config.emoteInWheel(Emote.NONE));
		assertFalse(config.toggleEmoteInWheel(emote));
		assertFalse(config.emoteInWheel(emote));
		assertTrue(config.toggleEmoteInWheel(emote));
		assertTrue(config.emoteInWheel(emote));
	}

	@Test
	void laInterfazNoDejaLaRuedaSinEmotes() {
		MotionConfig config = MotionConfig.defaults();
		while (config.wheelEmotes().size() > 1) {
			config.toggleEmoteInWheel(config.wheelEmotes().get(0));
		}
		Emote last = config.wheelEmotes().get(0);

		assertFalse(config.toggleEmoteInWheel(last));
		assertTrue(config.emoteInWheel(last));
	}

	@Test
	void migraLaRuedaAntiguaALosCuatroEmotesNuevos() {
		String oldJson = """
				{"schemaVersion":3,"emoteWheel":["wave","laugh","cry","nod"]}
				""";

		MotionConfig migrated = MotionConfigIO.fromJson(oldJson);

		assertEquals(List.of("wave", "clap", "angry", "celebrate"), migrated.emoteWheel);
	}

	@Test
	void unaRuedaVaciaSeRellenaAlNormalizar() {
		MotionConfig config = MotionConfig.defaults();
		config.emoteWheel.clear();

		config.normalize();

		assertEquals(MotionConfig.defaults().emoteWheel, config.emoteWheel);
	}

	@Test
	void recuperaLaConfiguracionSiElJsonEstaCorrupto() throws IOException {
		Path file = temporaryDirectory.resolve("motioncraft.json");
		Files.writeString(file, "{ esto no es json");

		MotionConfig loaded = MotionConfigIO.loadOrCreate(file);

		assertTrue(loaded.enabled);
		assertTrue(Files.exists(file.resolveSibling("motioncraft.json.bak")));
	}
}
