package com.baguncatotal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Gelatina Pula-Pula: quica ainda mais que slime e anula dano de queda (agache para pousar normal). */
public class BouncyBlock extends Block {
    private static final double BOUNCE = 1.25;
    private static final double MAX_SPEED = 2.2;

    public BouncyBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (entity.isShiftKeyDown()) {
            super.fallOn(level, state, pos, entity, fallDistance);
        } else {
            entity.causeFallDamage(fallDistance, 0.0F, level.damageSources().fall());
        }
    }

    @Override
    public void updateEntityMovementAfterFallOn(BlockGetter level, Entity entity) {
        if (entity.isShiftKeyDown()) {
            super.updateEntityMovementAfterFallOn(level, entity);
            return;
        }
        Vec3 motion = entity.getDeltaMovement();
        if (motion.y < 0.0) {
            double factor = entity instanceof LivingEntity ? BOUNCE : BOUNCE * 0.8;
            double newY = Math.min(-motion.y * factor, MAX_SPEED);
            entity.setDeltaMovement(motion.x, newY, motion.z);
        }
    }
}
