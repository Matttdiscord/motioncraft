package com.motioncraft.client.config;

import com.motioncraft.client.MotionCraftClient;
import com.motioncraft.config.MotionConfig;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MotionPerformanceScreen extends MotionScreen {
	private final MotionConfig config;

	public MotionPerformanceScreen(Screen parent) {
		super(parent, Component.translatable("motioncraft.screen.performance.title"));
		this.config = MotionCraftClient.get().config();
	}

	@Override
	protected void init() {
		int x = this.width / 2 - 155;
		int top = Math.max(40, (this.height - 150) / 2);

		addRenderableWidget(toggleButton(x, top, 310, 20,
				value -> Component.translatable("motioncraft.option.frame_by_frame", onOff(value)),
				() -> config.frameByFrame,
				value -> config.frameByFrame = value,
				Component.translatable("motioncraft.tooltip.frame_by_frame")));

		addRenderableWidget(toggleButton(x, top + 24, 310, 20,
				value -> Component.translatable("motioncraft.option.lod", onOff(value)),
				() -> config.lod,
				value -> config.lod = value,
				Component.translatable("motioncraft.tooltip.lod")));

		addRenderableWidget(toggleButton(x, top + 48, 310, 20,
				value -> Component.translatable("motioncraft.option.first_person", onOff(value)),
				() -> config.firstPerson,
				value -> config.firstPerson = value,
				Component.translatable("motioncraft.tooltip.first_person")));

		addRenderableWidget(slider(x, top + 72, 310, 20, 8.0, 128.0, config.maxDistance,
				value -> Component.translatable("motioncraft.option.max_distance", Math.round(value)),
				value -> config.maxDistance = value.floatValue(),
				Component.translatable("motioncraft.tooltip.max_distance")));

		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.back"), button -> this.onClose())
				.bounds(this.width / 2 - 75, top + 104, 150, 20)
				.build());
	}
}
