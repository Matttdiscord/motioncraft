package com.motioncraft.client.config;

import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import com.motioncraft.client.MotionCraftClient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

abstract class MotionScreen extends Screen {
	protected final Screen parent;

	protected MotionScreen(Screen parent, Component title) {
		super(title);
		this.parent = parent;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		MotionCraftClient.get().saveConfig();
		this.minecraft.gui.setScreen(parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
	}

	protected Button toggleButton(int x, int y, int width, int height, Function<Boolean, Component> message,
			Supplier<Boolean> getter, Consumer<Boolean> setter, Component tooltip) {
		return Button.builder(message.apply(getter.get()), button -> {
			boolean next = !getter.get();
			setter.accept(next);
			button.setMessage(message.apply(next));
			MotionCraftClient.get().saveConfig();
		}).bounds(x, y, width, height).tooltip(Tooltip.create(tooltip)).build();
	}

	protected AbstractSliderButton slider(int x, int y, int width, int height, double min, double max, double value,
			DoubleFunction<Component> formatter, Consumer<Double> setter, Component tooltip) {
		return new MotionSlider(x, y, width, height, min, max, value, formatter, setter, tooltip);
	}

	protected static Component onOff(boolean value) {
		return Component.translatable(value ? "motioncraft.state.on" : "motioncraft.state.off");
	}

	protected static Component enabledDisabled(boolean value) {
		return Component.translatable(value ? "motioncraft.state.enabled" : "motioncraft.state.disabled");
	}

	private static final class MotionSlider extends AbstractSliderButton {
		private final double min;
		private final double max;
		private final DoubleFunction<Component> formatter;
		private final Consumer<Double> onValue;

		private MotionSlider(int x, int y, int width, int height, double min, double max, double value,
				DoubleFunction<Component> formatter, Consumer<Double> onValue, Component tooltip) {
			super(x, y, width, height, Component.empty(), normalize(value, min, max));
			this.min = min;
			this.max = max;
			this.formatter = formatter;
			this.onValue = onValue;
			this.setTooltip(Tooltip.create(tooltip));
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(this.formatter.apply(currentValue()));
		}

		@Override
		protected void applyValue() {
			this.onValue.accept(currentValue());
		}

		@Override
		public void onRelease(MouseButtonEvent event) {
			super.onRelease(event);
			MotionCraftClient.get().saveConfig();
		}

		private double currentValue() {
			return this.min + (this.max - this.min) * this.value;
		}

		private static double normalize(double value, double min, double max) {
			if (max <= min) {
				return 0.0;
			}
			return Math.max(0.0, Math.min(1.0, (value - min) / (max - min)));
		}
	}
}
