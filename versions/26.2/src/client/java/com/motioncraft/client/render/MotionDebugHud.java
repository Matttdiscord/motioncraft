package com.motioncraft.client.render;

import com.motioncraft.MotionCraft;
import com.motioncraft.client.MotionCraftClient;
import com.motioncraft.client.motion.MotionDebugSnapshot;
import com.motioncraft.engine.Bone;
import com.motioncraft.engine.Pose;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class MotionDebugHud {
	private static final int BACKGROUND = 0xC0000000;
	private static final int TITLE = 0xFF6FE3C1;
	private static final int TEXT = 0xFFF1F5F9;
	private static final int MUTED = 0xFF8A94A6;
	private static final int ACCENT = 0xFFFFD166;
	private static final int LINE_HEIGHT = 10;
	private static final int PADDING = 4;

	private MotionDebugHud() {
	}

	public static void register() {
		HudElementRegistry.addLast(MotionCraft.id("debug"),
				(graphics, deltaTracker) -> render(graphics));
	}

	private static void render(GuiGraphicsExtractor graphics) {
		MotionCraftClient client = MotionCraftClient.get();
		if (client == null || !client.debugHudEnabled()) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.debugEntries.isOverlayVisible()) {
			return;
		}
		MotionDebugSnapshot snapshot = client.debugSnapshot();
		if (snapshot == null) {
			return;
		}

		String locomotion = id(snapshot.locomotion(), "motioncraft.debug.none");
		String oneShot = id(snapshot.oneShot(), "motioncraft.debug.none");
		String action = layer(snapshot.action(), snapshot.actionWeight());
		String equipment = layer(snapshot.equipment(), snapshot.equipmentWeight());
		String ambient = layer(snapshot.ambient(), snapshot.ambientWeight());
		String inspect = layer(snapshot.inspect(), snapshot.inspectWeight());
		String status = layer(snapshot.status(), snapshot.statusWeight());
		String reaction = layer(snapshot.reaction(), snapshot.reactionWeight());
		String emote = snapshot.emotePlaying()
				? Component.translatable(snapshot.emote().translationKey()).getString()
				: text("motioncraft.debug.none");
		String pose = poseSummary(snapshot.pose());

		int width = 190;
		int lines = 12;
		int height = PADDING * 2 + LINE_HEIGHT * lines;
		int x = 4;
		int y = 4;
		graphics.fill(x, y, x + width, y + height, BACKGROUND);

		int textX = x + PADDING;
		int textY = y + PADDING;
		graphics.text(minecraft.font, text("motioncraft.debug.title"), textX, textY, TITLE);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.hint"), textX, textY, MUTED);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.locomotion", locomotion), textX, textY, TEXT);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.one_shot", oneShot), textX, textY,
				snapshot.oneShot() == null ? MUTED : ACCENT);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.layer", text("motioncraft.debug.action"), action),
				textX, textY, TEXT);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.layer", text("motioncraft.debug.equipment"), equipment),
				textX, textY, TEXT);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.layer", text("motioncraft.debug.ambient"), ambient),
				textX, textY, TEXT);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.layer", text("motioncraft.debug.inspect"), inspect),
				textX, textY, TEXT);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.layer", text("motioncraft.debug.status"), status),
				textX, textY, TEXT);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.layer", text("motioncraft.debug.reaction"), reaction),
				textX, textY, TEXT);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.emote", emote), textX, textY,
				snapshot.emotePlaying() ? ACCENT : MUTED);
		textY += LINE_HEIGHT;
		graphics.text(minecraft.font, text("motioncraft.debug.pose", pose), textX, textY, MUTED);
	}

	private static String id(String id, String fallbackKey) {
		return id == null ? text(fallbackKey) : id;
	}

	private static String poseSummary(Pose pose) {
		if (pose == null || pose.isZero()) {
			return text("motioncraft.debug.none");
		}
		return Math.round(pose.pitch(Bone.BODY)) + "° / "
				+ Math.round(pose.yaw(Bone.BODY)) + "° / "
				+ Math.round(pose.roll(Bone.BODY)) + "°";
	}

	private static String layer(String id, float weight) {
		if (id == null || weight < 0.01f) {
			return text("motioncraft.debug.none");
		}
		return id + " " + Math.round(weight * 100.0f) + "%";
	}

	private static String text(String key, Object... args) {
		return Component.translatable(key, args).getString();
	}
}
