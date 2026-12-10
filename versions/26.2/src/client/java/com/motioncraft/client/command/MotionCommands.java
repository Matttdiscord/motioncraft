package com.motioncraft.client.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.motioncraft.client.MotionCraftClient;
import com.motioncraft.engine.MotionClipRegistry;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

public final class MotionCommands {
	private MotionCommands() {
	}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
				dispatcher.register(ClientCommands.literal("motioncraft")
						.then(ClientCommands.literal("play")
								.then(ClientCommands.argument("clip", StringArgumentType.string())
										.suggests((context, builder) -> {
											for (String id : MotionClipRegistry.shared().resolve().keySet()) {
												builder.suggest(id);
											}
											return builder.buildFuture();
										})
										.executes(context -> play(
												StringArgumentType.getString(context, "clip"),
												context.getSource()))))
						.then(ClientCommands.literal("reload")
								.executes(context -> reload(context.getSource())))));
	}

	private static int play(String id, FabricClientCommandSource source) {
		MotionCraftClient client = MotionCraftClient.get();
		if (client == null || !client.playClip(id)) {
			source.sendError(Component.literal("Clip desconocido o desactivado: " + id));
			return 0;
		}
		source.sendFeedback(Component.literal("Reproduciendo " + id));
		return 1;
	}

	private static int reload(FabricClientCommandSource source) {
		MotionCraftClient client = MotionCraftClient.get();
		if (client == null) {
			source.sendError(Component.literal("MotionCraft no está inicializado"));
			return 0;
		}
		int custom = client.reloadAnimations();
		source.sendFeedback(Component.literal("Animaciones recargadas: " + custom + " personalizadas"));
		return 1;
	}
}
