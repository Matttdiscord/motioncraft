package com.motioncraft;

import java.nio.file.Path;

import com.motioncraft.config.RelayConfig;
import com.motioncraft.config.RelayConfigIO;
import com.motioncraft.engine.Emote;
import com.motioncraft.network.EmotePayload;
import com.motioncraft.network.RelayLimiter;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MotionCraft implements ModInitializer {
	public static final String MOD_ID = "motioncraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static RelayConfig relayConfig = RelayConfig.defaults();
	private static RelayLimiter relayLimiter = new RelayLimiter(relayConfig.maxEmotes,
			relayConfig.windowSeconds);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("motioncraft-server.json");
		relayConfig = RelayConfigIO.loadOrCreate(file);
		relayLimiter = new RelayLimiter(relayConfig.maxEmotes, relayConfig.windowSeconds);

		PayloadTypeRegistry.serverboundPlay().register(EmotePayload.TYPE, EmotePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(EmotePayload.TYPE, EmotePayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(EmotePayload.TYPE, (payload, context) -> {
			Emote emote = payload.emote();
			ServerPlayer sender = context.player();
			int protocol = payload.protocol();
			context.server().execute(() -> {
				if (protocol != EmotePayload.PROTOCOL_VERSION) {
					return;
				}
				if (!relayConfig.enabled) {
					return;
				}
				if (!relayLimiter.allow(sender.getUUID(), System.currentTimeMillis())) {
					return;
				}
				relayEmote(sender, emote);
			});
		});

		LOGGER.info("MotionCraft inicializado: movimiento natural, Minecraft vivo."
				+ " Relay de emotes: {} (radio {} bloques, {} por {} s)",
				relayConfig.enabled ? "activado" : "desactivado",
				Math.round(relayConfig.radius),
				relayConfig.maxEmotes,
				relayConfig.windowSeconds);
	}

	public static RelayConfig relayConfig() {
		return relayConfig;
	}

	private static void relayEmote(ServerPlayer sender, Emote emote) {
		double radiusSq = relayConfig.radius * relayConfig.radius;
		EmotePayload outbound = new EmotePayload(sender.getUUID(), emote);
		for (ServerPlayer target : sender.level().players()) {
			if (target == sender || target.distanceToSqr(sender) > radiusSq) {
				continue;
			}
			if (!ServerPlayNetworking.canSend(target, EmotePayload.TYPE)) {
				continue;
			}
			ServerPlayNetworking.send(target, outbound);
		}
	}
}
