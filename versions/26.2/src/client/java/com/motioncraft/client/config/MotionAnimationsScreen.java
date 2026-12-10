package com.motioncraft.client.config;

import java.util.ArrayList;
import java.util.List;

import com.motioncraft.client.MotionCraftClient;
import com.motioncraft.config.MotionConfig;
import com.motioncraft.engine.MotionCategory;
import com.motioncraft.engine.MotionClips;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MotionAnimationsScreen extends MotionScreen {
	private static final List<String> CLIPS = buildClips();

	private final MotionConfig config;
	private int page;
	private int pageSize = 10;
	private int pageCount = 1;

	public MotionAnimationsScreen(Screen parent) {
		super(parent, Component.translatable("motioncraft.screen.animations.title"));
		this.config = MotionCraftClient.get().config();
	}

	private static List<String> buildClips() {
		List<String> ids = new ArrayList<>();
		for (MotionCategory category : MotionCategory.values()) {
			ids.addAll(MotionClips.configIds(category));
		}
		return List.copyOf(ids);
	}

	@Override
	protected void init() {
		int rows = Math.max(4, (this.height - 92) / 22);
		pageSize = rows * 2;
		pageCount = Math.max(1, (CLIPS.size() + pageSize - 1) / pageSize);
		page = Math.max(0, Math.min(page, pageCount - 1));

		int x = this.width / 2 - 155;
		int top = 34;
		int start = page * pageSize;
		int end = Math.min(CLIPS.size(), start + pageSize);

		for (int i = start; i < end; i++) {
			int slot = i - start;
			String id = CLIPS.get(i);
			Component label = Component.translatable("motioncraft.clip." + id);
			int cx = x + (slot % 2) * 158;
			int cy = top + (slot / 2) * 22;

			addRenderableWidget(toggleButton(cx, cy, 152, 20,
					value -> Component.translatable("motioncraft.option.value", label, onOff(value)),
					() -> config.animationEnabled(id),
					value -> config.setAnimationEnabled(id, value),
					Component.translatable("motioncraft.tooltip.clip")));
		}

		int bottom = Math.min(this.height - 28, top + rows * 22 + 6);
		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.previous"),
				button -> {
					page = Math.max(0, page - 1);
					this.rebuildWidgets();
				})
				.bounds(x, bottom, 74, 20)
				.build()).active = page > 0;

		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.next"),
				button -> {
					page = Math.min(pageCount - 1, page + 1);
					this.rebuildWidgets();
				})
				.bounds(x + 78, bottom, 74, 20)
				.build()).active = page < pageCount - 1;

		addRenderableWidget(Button.builder(Component.translatable("motioncraft.option.back"), button -> this.onClose())
				.bounds(x + 158, bottom, 152, 20)
				.tooltip(Tooltip.create(Component.translatable("motioncraft.tooltip.back")))
				.build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font,
				Component.translatable("motioncraft.screen.page", page + 1, pageCount),
				this.width / 2, this.height - 20, 0xA8B8B0);
	}
}
