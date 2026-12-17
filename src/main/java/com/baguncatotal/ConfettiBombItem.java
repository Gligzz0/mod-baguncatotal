package com.baguncatotal;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Bomba de Confete: explode em festa e faz os bichos por perto flutuarem e brilharem. */
public class ConfettiBombItem extends Item {
    public ConfettiBombItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            Vec3 p = player.position().add(0, 1.0, 0);
            serverLevel.sendParticles(ParticleTypes.FIREWORK, p.x, p.y, p.z, 120, 2.5, 1.5, 2.5, 0.15);
            serverLevel.sendParticles(ParticleTypes.NOTE, p.x, p.y + 0.5, p.z, 25, 2.0, 1.0, 2.0, 1.0);
            serverLevel.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 40, 2.5, 1.5, 2.5, 0.08);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                    SoundSource.PLAYERS, 1.2F, 1.0F);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE,
                    SoundSource.PLAYERS, 1.2F, 1.0F);

            for (LivingEntity mob : Spawner.nearbyMobs(serverLevel, p, 6.0)) {
                mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 1));
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            }
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
