package com.motioncraft.network;

import java.util.UUID;

import com.motioncraft.MotionCraft;
import com.motioncraft.engine.Emote;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record EmotePayload(UUID player, int protocol, Emote emote) implements CustomPacketPayload {
	public static final int PROTOCOL_VERSION = 2;

	public static final CustomPacketPayload.Type<EmotePayload> TYPE =
			new CustomPacketPayload.Type<>(MotionCraft.id("emote"));

	private static final Emote[] EMOTES = Emote.values();

	public EmotePayload(UUID player, Emote emote) {
		this(player, PROTOCOL_VERSION, emote);
	}

	public static final StreamCodec<RegistryFriendlyByteBuf, EmotePayload> CODEC =
			StreamCodec.composite(
					UUIDUtil.STREAM_CODEC, EmotePayload::player,
					ByteBufCodecs.VAR_INT, EmotePayload::protocol,
					ByteBufCodecs.VAR_INT, payload -> payload.emote().ordinal(),
					(uuid, protocol, ordinal) -> new EmotePayload(uuid, protocol, emoteFromOrdinal(ordinal)));

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	private static Emote emoteFromOrdinal(int ordinal) {
		return ordinal >= 0 && ordinal < EMOTES.length ? EMOTES[ordinal] : Emote.NONE;
	}
}
