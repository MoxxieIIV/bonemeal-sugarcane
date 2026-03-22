package com.example.bonemealsugarcane.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.Fertilizable;
import net.minecraft.item.BoneMealItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/**
 * Mixin that implements the Fertilizable interface behaviour on SugarCaneBlock.
 *
 * Sugar cane in vanilla does NOT implement Fertilizable, so bonemeal does nothing.
 * This mixin adds the interface and overrides the relevant methods so that:
 *   - isFertilizable() returns true whenever the cane column is below the max height (3).
 *   - canGrow() always returns true (random chance handled by vanilla bonemeal logic externally).
 *   - grow() advances the cane's age by the amount needed to trigger one growth step,
 *     or directly places a new block if the cane is already at max age but below max height.
 *
 * Max natural sugar cane height is 3 blocks. The block tracks growth via the AGE property
 * (0-15); at age 15 a new cane block is placed on top during random ticks.
 */
@Mixin(SugarCaneBlock.class)
public abstract class SugarCaneBlockMixin extends Block implements Fertilizable {

    // Maximum height (in blocks) that natural sugar cane will grow to.
    private static final int MAX_CANE_HEIGHT = 3;

    public SugarCaneBlockMixin(Settings settings) {
        super(settings);
    }

    /**
     * Returns true (cane can be fertilised) when the total column height is below MAX_CANE_HEIGHT.
     */
    @Override
    public boolean isFertilizable(BlockView world, BlockPos pos, BlockState state) {
        return getCaneHeight(world, pos) < MAX_CANE_HEIGHT;
    }

    /**
     * Always allow growth when fertilisable — bonemeal should work every use.
     */
    @Override
    public boolean canGrow(World world, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    /**
     * Perform one full growth step:
     * - If the current block's age < 15, set it to 15 so the next random tick places a new block.
     * - Then immediately trigger randomTick to place the new cane block now rather than waiting.
     *
     * This gives instant +1 height each time bonemeal is used, matching how wheat/carrots behave.
     */
    @Override
    public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
        // Find the top of the cane column
        BlockPos topPos = pos;
        while (world.getBlockState(topPos.up()).isOf(Blocks.SUGAR_CANE)) {
            topPos = topPos.up();
        }

        BlockState topState = world.getBlockState(topPos);

        // Check there's room above
        BlockPos above = topPos.up();
        if (world.getBlockState(above).isAir() && getCaneHeight(world, pos) < MAX_CANE_HEIGHT) {
            // Set age to 15 so the randomTick logic places a new block
            world.setBlockState(topPos, topState.with(SugarCaneBlock.AGE, 15), Block.NOTIFY_LISTENERS);
            // Trigger randomTick immediately to place the new cane
            world.getBlockState(topPos).randomTick(world, topPos, random);
        }
    }

    // -----------------------------------------------------------------------
    // Helper: count how many sugar cane blocks are in the column at/above pos
    // -----------------------------------------------------------------------
    private int getCaneHeight(BlockView world, BlockPos pos) {
        // Walk down to find the base of the column
        BlockPos base = pos;
        while (world.getBlockState(base.down()).isOf(Blocks.SUGAR_CANE)) {
            base = base.down();
        }
        // Count upward
        int height = 0;
        BlockPos cur = base;
        while (world.getBlockState(cur).isOf(Blocks.SUGAR_CANE)) {
            height++;
            cur = cur.up();
        }
        return height;
    }
}
