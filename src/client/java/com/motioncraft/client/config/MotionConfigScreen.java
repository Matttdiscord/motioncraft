package com.motioncraft.client.config;

import java.util.Locale;

import com.motioncraft.client.MotionCraftClient;
import com.motioncraft.config.MotionConfig;
import com.motioncraft.engine.MotionCategory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MotionConfigScreen extends MotionScreen {
	private final MotionConfig config;

	public MotionConfigScreen(Screen parent) {
		super(parent, Component.translatable("motioncraft.screen.title"));
		this.config = MotionCraftClient.get().config();
	}

	@Override
	protected void init() {
		int x = this.width / 2 - 155;
		int top = Math.max(36, (this.height - 196) / 2);

		addRenderableWidget(toggleButton(x, top, 310, 20,
				value -> Component.translatable("motioncraft.option.enabled", enabledDisabled(value)),
				() -> config.enabled,
				value -> config.enabled = value,
				Component.translatable("motioncraft.tooltip.enabled")));

		MotionCategory[] categories = MotionCategory.values();
		for (int i = 0; i < categories.length; i++) {
			MotionCategory category = categories[i];
			int cx = x + (i % 2) * 158;
			int cy = top + 24 + (i / 2) * 24;
			Component label = Component.translatable("motioncraft.category." + category.key());

			addRenderableWidget(toggleButton(cx, cy, 152, 20,
					value -> Component.translatable("motioncraft.option.value", label, enabledDisabled(value)),
					() -> config.categoryEnabled(category),
					value -> config.setCategoryEnabled(category, value),
					Component.translatable("motioncraft.tooltip.category")));
		}

		addRenderableWidget(slider(x, top + 76, 310, 20, 0.0, 2.0, config.intensity,
				value -> Component.translatable("motioncraft.option.intensity", Math.round(value * 100.0)),
				value -> config.intensity = value.floatValue(),
				Component.translatable("motioncraft.tooltip.intensity")));

		addRenderableWidget(slider(x, top + 100, 310, 20, 0.25, 3.0, config.speed,
				value -> Component.translatable("motioncraft.option.speed",
						String.format(Locale.ROOT, "%.2f", value)),
				value -> config.speed = value.floatValue(),
				Component.translatable("motioncraft.tooltip.speed")));

		addRenderableWidget(slider(x, top + 124, 310, 20, 0.0, 0.5, config.transitionSeconds,
				value -> Component.translatable("motioncraft.option.transition",
						String.format(Locale.ROOT, "%.2f", value)),
				value -> config.transitionSeconds = value.floatValue(),
				Component.translatable("motioncraft.tooltip.transition")));

		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.animations"),
				button -> this.minecraft.gui.setScreen(new MotionAnimationsScreen(this)))
				.bounds(x, top + 152, 100, 20)
				.tooltip(Tooltip.create(Component.translatable("motioncraft.tooltip.animations")))
				.build());

		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.emotes"),
				button -> this.minecraft.gui.setScreen(new MotionEmoteWheelScreen(this)))
				.bounds(x + 105, top + 152, 100, 20)
				.tooltip(Tooltip.create(Component.translatable("motioncraft.tooltip.emotes")))
				.build());

		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.performance"),
				button -> this.minecraft.gui.setScreen(new MotionPerformanceScreen(this)))
				.bounds(x + 210, top + 152, 100, 20)
				.tooltip(Tooltip.create(Component.translatable("motioncraft.tooltip.performance")))
				.build());

		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.reset"), button -> {
			MotionCraftClient.get().resetConfig();
			this.minecraft.gui.setScreen(new MotionConfigScreen(this.parent));
		}).bounds(x, top + 176, 152, 20)
				.tooltip(Tooltip.create(Component.translatable("motioncraft.tooltip.reset")))
				.build());

		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.done"), button -> this.onClose())
				.bounds(x + 158, top + 176, 152, 20)
				.build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, Component.translatable("motioncraft.screen.subtitle"),
				this.width / 2, 24, 0xA8B8B0);
	}
}
