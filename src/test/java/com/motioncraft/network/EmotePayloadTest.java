package com.motioncraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import com.motioncraft.engine.Emote;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;

import org.junit.jupiter.api.Test;

class EmotePayloadTest {
	@Test
	void codificaYDecodificaElEmote() {
		UUID player = UUID.randomUUID();
		RegistryFriendlyByteBuf buffer = buffer();
		EmotePayload original = new EmotePayload(player, Emote.WAVE);

		EmotePayload.CODEC.encode(buffer, original);
		EmotePayload decoded = EmotePayload.CODEC.decode(buffer);

		assertEquals(original, decoded);
		assertEquals(EmotePayload.PROTOCOL_VERSION, decoded.protocol());
	}

	@Test
	void conservaUnaVersionDeProtocoloDistinta() {
		RegistryFriendlyByteBuf buffer = buffer();
		UUID player = UUID.randomUUID();
		EmotePayload original = new EmotePayload(player, EmotePayload.PROTOCOL_VERSION + 7, Emote.ANGRY);

		EmotePayload.CODEC.encode(buffer, original);
		EmotePayload decoded = EmotePayload.CODEC.decode(buffer);

		assertEquals(original, decoded);
		assertEquals(Emote.ANGRY, decoded.emote());
	}

	@Test
	void unOrdinalDesconocidoSeConvierteEnNinguno() {
		RegistryFriendlyByteBuf buffer = buffer();
		UUIDUtil.STREAM_CODEC.encode(buffer, UUID.randomUUID());
		ByteBufCodecs.VAR_INT.encode(buffer, EmotePayload.PROTOCOL_VERSION);
		ByteBufCodecs.VAR_INT.encode(buffer, 99);

		EmotePayload decoded = EmotePayload.CODEC.decode(buffer);

		assertEquals(Emote.NONE, decoded.emote());
	}

	private static RegistryFriendlyByteBuf buffer() {
		return new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
	}
}
