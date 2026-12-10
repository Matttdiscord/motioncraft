package com.motioncraft.client.motion;

import com.motioncraft.engine.ToolKind;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ToolResolver {
	private ToolResolver() {
	}

	public static ToolKind resolve(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return ToolKind.NONE;
		}

		var holder = stack.typeHolder();
		if (holder.is(ItemTags.SWORDS)) {
			return ToolKind.SWORD;
		}
		if (holder.is(ItemTags.AXES)) {
			return ToolKind.AXE;
		}
		if (holder.is(ItemTags.PICKAXES)) {
			return ToolKind.PICKAXE;
		}
		if (holder.is(ItemTags.SHOVELS)) {
			return ToolKind.SHOVEL;
		}
		if (holder.is(ItemTags.HOES)) {
			return ToolKind.HOE;
		}
		if (holder.is(ItemTags.MACE_ENCHANTABLE)) {
			return ToolKind.MACE;
		}
		if (holder.is(ItemTags.BOW_ENCHANTABLE)) {
			return ToolKind.BOW;
		}
		if (holder.is(ItemTags.CROSSBOW_ENCHANTABLE)) {
			return ToolKind.CROSSBOW;
		}
		if (holder.is(ItemTags.TRIDENT_ENCHANTABLE)) {
			return ToolKind.TRIDENT;
		}
		if (holder.is(ItemTags.SPEARS)) {
			return ToolKind.SPEAR;
		}

		Item item = stack.getItem();
		if (item == Items.SHIELD) {
			return ToolKind.SHIELD;
		}
		if (item == Items.SPYGLASS) {
			return ToolKind.SPYGLASS;
		}
		if (item == Items.BRUSH) {
			return ToolKind.BRUSH;
		}
		if (item == Items.FISHING_ROD) {
			return ToolKind.FISHING_ROD;
		}
		if (item == Items.GOAT_HORN) {
			return ToolKind.GOAT_HORN;
		}
		if (item == Items.TORCH || item == Items.SOUL_TORCH || item == Items.REDSTONE_TORCH
				|| item == Items.LANTERN || item == Items.SOUL_LANTERN) {
			return ToolKind.TORCH;
		}
		if (item == Items.MAP || item == Items.FILLED_MAP) {
			return ToolKind.MAP;
		}
		if (item == Items.COMPASS || item == Items.RECOVERY_COMPASS) {
			return ToolKind.COMPASS;
		}
		if (item == Items.CLOCK) {
			return ToolKind.CLOCK;
		}
		if (item == Items.SHEARS) {
			return ToolKind.SHEARS;
		}
		if (item == Items.FLINT_AND_STEEL) {
			return ToolKind.FLINT_AND_STEEL;
		}
		return ToolKind.NONE;
	}

	public static boolean isBlockItem(ItemStack stack) {
		return stack != null && !stack.isEmpty() && stack.getItem() instanceof BlockItem;
	}
}
