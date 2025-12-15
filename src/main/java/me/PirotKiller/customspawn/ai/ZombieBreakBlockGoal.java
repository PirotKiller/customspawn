package me.PirotKiller.customspawn.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

public class ZombieBreakBlockGoal extends Goal {
    private final Zombie zombie;
    private BlockPos targetBlock;
    private int breakTime;

    public ZombieBreakBlockGoal(Zombie zombie) {
        this.zombie = zombie;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.zombie.getTarget();
        if (target == null)
            return false;
        if (!this.zombie.getNavigation().isDone()) {
            // If moving, check if stuck or blocked
            // Simple check: check block in front or at head level
            BlockPos pos = this.zombie.blockPosition().relative(this.zombie.getDirection());
            // Check head and feet
            if (isBreakable(pos) || isBreakable(pos.above())) {
                this.targetBlock = isBreakable(pos) ? pos : pos.above();
                return true;
            }
        }
        return false;
    }

    private boolean isBreakable(BlockPos pos) {
        BlockState state = this.zombie.level().getBlockState(pos);
        Block block = state.getBlock();
        // Check for light sources, glass, fences
        // Light sources is broad. Let's check for specific blocks or tags.
        // Glass: Blocks.GLASS, Blocks.GLASS_PANE, stained variants
        // Fences: BlockTags.FENCES
        // Light sources: Blocks.TORCH, Blocks.LANTERN, Blocks.GLOWSTONE, etc.
        // Or check light emission? state.getLightEmission() > 0?

        if (state.isAir())
            return false;

        if (state.is(BlockTags.FENCES) || state.is(BlockTags.FENCE_GATES))
            return true;
        if (state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE))
            return true;
        // Check for stained glass/panes if needed, usually covered by tags or manual
        // check.
        // Vanilla doesn't have a "glass" tag commonly used for all glass, but
        // "impermeable" maybe?
        // Let's just check instance of or specific blocks.
        if (block instanceof net.minecraft.world.level.block.GlassBlock
                || block instanceof net.minecraft.world.level.block.StainedGlassBlock
                || block instanceof net.minecraft.world.level.block.StainedGlassPaneBlock
                || block instanceof net.minecraft.world.level.block.IronBarsBlock)
            return true; // Iron bars similar to panes

        // Light sources
        if (state.getLightEmission(this.zombie.level(), pos) > 0)
            return true;

        return false;
    }

    @Override
    public void start() {
        this.breakTime = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.targetBlock != null && isBreakable(this.targetBlock)
                && this.zombie.distanceToSqr(this.targetBlock.getX() + 0.5, this.targetBlock.getY() + 0.5,
                        this.targetBlock.getZ() + 0.5) < 4.0;
    }

    @Override
    public void stop() {
        this.targetBlock = null;
        this.breakTime = 0;
    }

    @Override
    public void tick() {
        if (this.targetBlock == null)
            return;

        this.zombie.getLookControl().setLookAt(this.targetBlock.getX() + 0.5, this.targetBlock.getY() + 0.5,
                this.targetBlock.getZ() + 0.5);

        this.breakTime++;
        int difficulty = this.zombie.level().getDifficulty().getId();
        int timeToBreak = 240 / difficulty; // Faster on hard

        if (this.breakTime % 5 == 0) {
            this.zombie.swing(this.zombie.getUsedItemHand());
            this.zombie.level().levelEvent(2001, this.targetBlock,
                    Block.getId(this.zombie.level().getBlockState(this.targetBlock)));
        }

        if (this.breakTime >= timeToBreak) {
            this.zombie.level().destroyBlock(this.targetBlock, true, this.zombie);
            this.breakTime = 0;
            // Maybe stop to recalculate path
        }
    }
}
