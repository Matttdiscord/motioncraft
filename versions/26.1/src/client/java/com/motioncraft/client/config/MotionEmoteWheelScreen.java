package com.motioncraft.client.config;

import com.motioncraft.client.MotionCraftClient;
import com.motioncraft.config.MotionConfig;
import com.motioncraft.engine.Emote;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MotionEmoteWheelScreen extends MotionScreen {
	private final MotionConfig config;

	public MotionEmoteWheelScreen(Screen parent) {
		super(parent, Component.translatable("motioncraft.screen.emotes.title"));
		this.config = MotionCraftClient.get().config();
	}

	@Override
	protected void init() {
		int x = this.width / 2 - 155;
		int top = Math.max(44, (this.height - 170) / 2);

		Emote[] emotes = wheelCandidates();
		for (int i = 0; i < emotes.length; i++) {
			Emote emote = emotes[i];
			int cx = x + (i % 2) * 158;
			int cy = top + (i / 2) * 22;
			Component label = Component.translatable(emote.translationKey());
			addRenderableWidget(toggleButton(cx, cy, 152, 20,
					value -> Component.translatable("motioncraft.option.value", label, onOff(value)),
					() -> config.emoteInWheel(emote),
					value -> config.toggleEmoteInWheel(emote),
					Component.translatable("motioncraft.tooltip.wheel_emote")));
		}

		int bottom = top + ((emotes.length + 1) / 2) * 22 + 8;
		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.back"),
				button -> this.onClose())
				.bounds(this.width / 2 - 75, bottom, 150, 20)
				.tooltip(Tooltip.create(Component.translatable("motioncraft.tooltip.back")))
				.build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, Component.translatable("motioncraft.screen.emotes.hint"),
				this.width / 2, this.height - 22, 0xA8B8B0);
	}

	private static Emote[] wheelCandidates() {
		Emote[] values = Emote.values();
		Emote[] result = new Emote[values.length - 1];
		int index = 0;
		for (Emote emote : values) {
			if (emote != Emote.NONE) {
				result[index++] = emote;
			}
		}
		return result;
	}
}
