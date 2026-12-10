package com.motioncraft.client.motion;

import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeaconBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class ContainerBlocks {
	private ContainerBlocks() {
	}

	public static boolean isContainer(BlockState state) {
		if (state == null) {
			return false;
		}
		Block block = state.getBlock();
		return block instanceof AbstractChestBlock<?>
				|| block instanceof BarrelBlock
				|| block instanceof ShulkerBoxBlock
				|| block instanceof CraftingTableBlock
				|| block instanceof AbstractFurnaceBlock
				|| block instanceof BrewingStandBlock
				|| block instanceof EnchantingTableBlock
				|| block instanceof AnvilBlock
				|| block instanceof BeaconBlock
				|| block instanceof GrindstoneBlock
				|| block instanceof StonecutterBlock
				|| block instanceof CartographyTableBlock
				|| block instanceof LoomBlock
				|| block instanceof SmithingTableBlock
				|| block instanceof LecternBlock
				|| block instanceof DispenserBlock
				|| block instanceof DropperBlock
				|| block instanceof HopperBlock;
	}
}
