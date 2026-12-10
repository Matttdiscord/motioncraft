package com.motioncraft.client.emote;

import java.util.List;

import com.motioncraft.client.MotionCraftClient;
import com.motioncraft.engine.Emote;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class EmoteWheelScreen extends Screen {
	private static final double TWO_PI = Math.PI * 2.0;
	private static final long QUICK_TAP_MILLIS = 250L;

	private static final int DISC = 0xA816181D;
	private static final int DISC_INNER = 0x60101216;
	private static final int BORDER = 0xF2E4E4E8;
	private static final int BORDER_SOFT = 0x80B8B8C0;
	private static final int SEPARATOR = 0x99D8D8DE;
	private static final int TEXT = 0xFFF2F2F4;
	private static final int TEXT_STRONG = 0xFFFFFFFF;
	private static final int MUTED = 0xFFC2C2C8;

	private static final int ACCENT_WAVE = 0xFFAFE0FF;
	private static final int ACCENT_CLAP = 0xFFFFE08A;
	private static final int ACCENT_ANGRY = 0xFFFF9A94;
	private static final int ACCENT_CELEBRATE = 0xFFFFC857;

	private final KeyMapping emoteKey;
	private final List<Emote> emotes;
	private final long openedAt;
	private boolean keyReleasedSinceOpen;
	private boolean closeOnRelease;
	private Emote hovered = Emote.NONE;

	public EmoteWheelScreen(KeyMapping emoteKey) {
		super(Component.translatable("motioncraft.emote.title"));
		this.emoteKey = emoteKey;
		List<Emote> configured = MotionCraftClient.get().wheelEmotes();
		this.emotes = configured.isEmpty() ? List.of(Emote.WAVE) : configured;
		this.openedAt = System.currentTimeMillis();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);

		int cx = width / 2;
		int cy = height / 2;
		int outer = (int) Math.min(130.0, Math.min(width, height) * 0.30);
		outer = Math.max(56, Math.min(outer, Math.min(width, height) / 2 - 26));
		int inner = (int) (outer * 0.48f);

		int iconScale = Math.max(1, Math.min(3, (outer - inner) / 20));
		double step = TWO_PI / emotes.size();

		updateHovered(mouseX, mouseY, cx, cy, inner, outer, step);

		fillCircle(graphics, cx, cy, outer, DISC);
		fillCircle(graphics, cx, cy, inner, DISC_INNER);
		drawRing(graphics, cx, cy, outer, 2, BORDER);
		drawRing(graphics, cx, cy, inner, 2, BORDER_SOFT);

		for (int i = 0; i < emotes.size(); i++) {
			double angle = angleFor(i, step);
			double boundary = angle + step / 2.0;
			drawSeparator(graphics, cx, cy, inner, outer, boundary);
			if (emotes.get(i) == hovered) {
				drawSector(graphics, cx, cy, inner, outer, angle, step,
						withAlpha(accentColor(emotes.get(i)), 0x5A));
			}
		}

		for (int i = 0; i < emotes.size(); i++) {
			Emote emote = emotes.get(i);
			double angle = angleFor(i, step);
			int radius = (inner + outer) / 2;
			int x = cx + (int) Math.round(Math.cos(angle) * radius);
			int y = cy + (int) Math.round(Math.sin(angle) * radius);
			boolean selected = emote == hovered;
			drawEmoteIcon(graphics, emote, x, y, iconScale,
					selected ? accentColor(emote) : TEXT);
		}

		boolean hasSelection = hovered != Emote.NONE;
		if (!hasSelection) {
			graphics.centeredText(font, Component.translatable("motioncraft.emote.title"),
					cx, cy - 4, MUTED);
		} else {
			graphics.centeredText(font, Component.translatable(hovered.translationKey()),
					cx, cy + outer + 8, accentColor(hovered));
			graphics.centeredText(font, Component.translatable("motioncraft.emote.click"),
					cx, cy + outer + 20, MUTED);
		}
		if (cy + outer + 36 <= height - 16) {
			graphics.centeredText(font, Component.translatable("motioncraft.emote.close"),
					width / 2, height - 18, MUTED);
		}
	}

	private void updateHovered(int mouseX, int mouseY, int cx, int cy, int inner, int outer, double step) {
		double dx = mouseX - cx;
		double dy = mouseY - cy;
		double distance = Math.sqrt(dx * dx + dy * dy);
		if (distance < inner * 0.90 || distance > outer * 1.12) {
			hovered = Emote.NONE;
			return;
		}
		double relative = Math.atan2(dy, dx) + Math.PI / 2.0;
		relative = (relative % TWO_PI + TWO_PI) % TWO_PI;
		int index = (int) Math.floor((relative + step / 2.0) / step) % emotes.size();
		hovered = emotes.get(index);
	}

	private static double angleFor(int index, double step) {
		return -Math.PI / 2.0 + index * step;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (emoteKey.matches(event)) {
			if (keyReleasedSinceOpen) {
				closeOnRelease = true;
			}
			return true;
		}
		if (event.key() == com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE || cancelsWithMovement(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		if (emoteKey.matches(event)) {
			keyReleasedSinceOpen = true;
			if (closeOnRelease) {
				closeOnRelease = false;
				onClose();
			} else if (hovered != Emote.NONE) {
				MotionCraftClient.get().playEmote(hovered);
				onClose();
			} else if (System.currentTimeMillis() - openedAt < QUICK_TAP_MILLIS) {
			} else {
				onClose();
			}
			return false;
		}
		return super.keyReleased(event);
	}

	private boolean cancelsWithMovement(KeyEvent event) {
		var options = minecraft.options;
		return options.keyUp.matches(event)
				|| options.keyDown.matches(event)
				|| options.keyLeft.matches(event)
				|| options.keyRight.matches(event)
				|| options.keyJump.matches(event)
				|| options.keyShift.matches(event)
				|| options.keySprint.matches(event)
				|| options.keyAttack.matches(event)
				|| options.keyUse.matches(event)
				|| options.keyInventory.matches(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			if (hovered != Emote.NONE) {
				MotionCraftClient.get().playEmote(hovered);
			}

			onClose();
			return true;
		}
		if (event.button() == 1) {
			onClose();
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void onClose() {
		MotionCraftClient.get().onEmoteWheelClosed();

		minecraft.gui.setScreen(null);
	}

	private static void fillCircle(GuiGraphicsExtractor graphics, int cx, int cy, int radius, int color) {
		for (int y = -radius; y <= radius; y++) {
			int x = (int) Math.sqrt(radius * (double) radius - y * (double) y);
			if (x > 0) {
				graphics.fill(cx - x, cy + y, cx + x + 1, cy + y + 1, color);
			}
		}
	}

	private static void drawRing(GuiGraphicsExtractor graphics, int cx, int cy, int radius, int thickness,
			int color) {
		for (int degrees = 0; degrees < 360; degrees++) {
			double angle = Math.toRadians(degrees);
			for (int layer = 0; layer < thickness; layer++) {
				int r = radius - layer;
				int px = cx + (int) Math.round(Math.cos(angle) * r);
				int py = cy + (int) Math.round(Math.sin(angle) * r);
				graphics.fill(px, py, px + 1, py + 1, color);
			}
		}
	}

	private static final int ICON_CELLS = 13;

	private static void drawEmoteIcon(GuiGraphicsExtractor graphics, Emote emote, int cx, int cy,
			int scale, int color) {
		int ox = cx - (ICON_CELLS * scale) / 2;
		int oy = cy - (ICON_CELLS * scale) / 2;
		fillCells(graphics, ox, oy, scale, 5, 1, 7, 3, color);
		fillCells(graphics, ox, oy, scale, 6, 5, 6, 9, color);
		iconLine(graphics, ox, oy, scale, 6, 9, 4, 12, color);
		iconLine(graphics, ox, oy, scale, 6, 9, 8, 12, color);
		switch (emote) {
			case WAVE -> {
				iconLine(graphics, ox, oy, scale, 6, 5, 9, 1, color);
				fillCells(graphics, ox, oy, scale, 9, 0, 10, 1, color);
				iconLine(graphics, ox, oy, scale, 6, 5, 3, 8, color);
			}
			case CLAP -> {
				iconLine(graphics, ox, oy, scale, 5, 5, 6, 8, color);
				iconLine(graphics, ox, oy, scale, 7, 5, 6, 8, color);
				fillCells(graphics, ox, oy, scale, 5, 8, 7, 8, color);
			}
			case ANGRY -> {
				iconLine(graphics, ox, oy, scale, 6, 5, 3, 9, color);
				iconLine(graphics, ox, oy, scale, 6, 5, 9, 9, color);
				fillCells(graphics, ox, oy, scale, 3, 0, 4, 0, color);
				fillCells(graphics, ox, oy, scale, 8, 0, 9, 0, color);
			}
			case CELEBRATE -> {
				iconLine(graphics, ox, oy, scale, 6, 5, 2, 1, color);
				iconLine(graphics, ox, oy, scale, 6, 5, 10, 1, color);
				fillCells(graphics, ox, oy, scale, 1, 0, 2, 1, color);
				fillCells(graphics, ox, oy, scale, 10, 0, 11, 1, color);
			}
			default -> {
			}
		}
	}

	private static void fillCells(GuiGraphicsExtractor graphics, int ox, int oy, int scale,
			int col0, int row0, int col1, int row1, int color) {
		graphics.fill(ox + col0 * scale, oy + row0 * scale,
				ox + (col1 + 1) * scale, oy + (row1 + 1) * scale, color);
	}

	private static void iconLine(GuiGraphicsExtractor graphics, int ox, int oy, int scale,
			int x0, int y0, int x1, int y1, int color) {
		int dx = Math.abs(x1 - x0);
		int sx = x0 < x1 ? 1 : -1;
		int dy = -Math.abs(y1 - y0);
		int sy = y0 < y1 ? 1 : -1;
		int error = dx + dy;
		while (true) {
			fillCells(graphics, ox, oy, scale, x0, y0, x0, y0, color);
			if (x0 == x1 && y0 == y1) {
				return;
			}
			int e2 = error * 2;
			if (e2 >= dy) {
				error += dy;
				x0 += sx;
			}
			if (e2 <= dx) {
				error += dx;
				y0 += sy;
			}
		}
	}

	private static void drawSector(GuiGraphicsExtractor graphics, int cx, int cy, int inner, int outer,
			double angle, double step, int color) {
		double half = step * 0.5 - 0.015;
		for (int r = inner + 2; r <= outer - 3; r++) {
			int samples = Math.max(12, (int) Math.ceil(r * half * 1.6));
			for (int s = 0; s <= samples; s++) {
				double a = angle - half + (2.0 * half * s) / samples;
				int px = cx + (int) Math.round(Math.cos(a) * r);
				int py = cy + (int) Math.round(Math.sin(a) * r);
				graphics.fill(px, py, px + 1, py + 1, color);
			}
		}
	}

	private static void drawSeparator(GuiGraphicsExtractor graphics, int cx, int cy, int inner, int outer,
			double boundary) {
		double cos = Math.cos(boundary);
		double sin = Math.sin(boundary);
		int x0 = cx + (int) Math.round(cos * (inner + 3));
		int y0 = cy + (int) Math.round(sin * (inner + 3));
		int x1 = cx + (int) Math.round(cos * (outer - 3));
		int y1 = cy + (int) Math.round(sin * (outer - 3));
		drawLine(graphics, x0, y0, x1, y1, SEPARATOR);

		int ox = (int) Math.round(-sin);
		int oy = (int) Math.round(cos);
		drawLine(graphics, x0 + ox, y0 + oy, x1 + ox, y1 + oy, SEPARATOR);
	}

	private static int accentColor(Emote emote) {
		return switch (emote) {
			case WAVE -> ACCENT_WAVE;
			case CLAP -> ACCENT_CLAP;
			case ANGRY -> ACCENT_ANGRY;
			case CELEBRATE -> ACCENT_CELEBRATE;
			default -> TEXT_STRONG;
		};
	}

	private static int withAlpha(int color, int alpha) {
		return (color & 0x00FFFFFF) | (alpha << 24);
	}

	private static void drawLine(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color) {
		iconLine(graphics, 0, 0, 1, x0, y0, x1, y1, color);
	}
}
