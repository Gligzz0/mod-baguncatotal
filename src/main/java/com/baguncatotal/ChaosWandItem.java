package com.baguncatotal;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Varinha do Caos: cada clique direito sorteia um efeito diferente e maluco. */
public class ChaosWandItem extends Item {
    public static final int EFFECT_COUNT = 9;

    public ChaosWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            HitResult hit = player.pick(30.0, 0.0F, false);
            Vec3 target = hit.getLocation();
            int roll = serverLevel.getRandom().nextInt(EFFECT_COUNT);

            runEffect(serverLevel, player, target, roll);

            player.sendOverlayMessage(Component.translatable("msg.bagunca_total.wand." + roll));
            player.getCooldowns().addCooldown(stack, 20);
            stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResult.SUCCESS;
    }

    private void runEffect(ServerLevel level, Player player, Vec3 target, int roll) {
        RandomSource random = level.getRandom();
        Vec3 pos = player.position();

        switch (roll) {
            case 0 -> // Raio no alvo
                    Spawner.spawn(level, EntityTypes.LIGHTNING_BOLT, target.x, target.y, target.z);

            case 1 -> { // Chuva de galinhas
                for (int i = 0; i < 6; i++) {
                    Spawner.spawn(level, EntityTypes.CHICKEN,
                            pos.x + (random.nextDouble() - 0.5) * 4.0,
                            pos.y + 6.0 + random.nextDouble() * 2.0,
                            pos.z + (random.nextDouble() - 0.5) * 4.0);
                }
            }

            case 2 -> { // Hora de voar
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 3));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 500, 0));
                level.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y, pos.z, 30, 0.4, 0.1, 0.4, 0.05);
            }

            case 3 -> { // Bichos leves e brilhantes
                for (LivingEntity mob : Spawner.nearbyMobs(level, pos, 8.0)) {
                    mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 80, 1));
                    mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                }
                level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 1, pos.z, 40, 3, 1.5, 3, 0.05);
            }

            case 4 -> { // Fofurização: animais viram bebês
                for (LivingEntity mob : Spawner.nearbyMobs(level, pos, 10.0)) {
                    if (mob instanceof AgeableMob baby) {
                        baby.setAge(-24000);
                        level.sendParticles(ParticleTypes.HEART, mob.getX(), mob.getY() + 1, mob.getZ(),
                                6, 0.3, 0.3, 0.3, 0.02);
                    }
                }
            }

            case 5 -> { // Confete + velocidade
                level.sendParticles(ParticleTypes.FIREWORK, pos.x, pos.y + 1, pos.z, 100, 2, 1.5, 2, 0.15);
                level.sendParticles(ParticleTypes.NOTE, pos.x, pos.y + 1.5, pos.z, 20, 1.5, 1, 1.5, 1.0);
                level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                        SoundSource.PLAYERS, 1.2F, 1.0F);
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 2));
            }

            case 6 -> { // Presente surpresa
                ItemStack[] prizes = {
                        new ItemStack(Items.CAKE), new ItemStack(Items.GOLDEN_APPLE),
                        new ItemStack(Items.DIAMOND, 2), new ItemStack(Items.EMERALD, 4),
                        new ItemStack(Items.COOKIE, 8), new ItemStack(Items.NAME_TAG),
                        new ItemStack(Items.COOKED_BEEF, 6), new ItemStack(Items.EXPERIENCE_BOTTLE, 5)
                };
                Spawner.drop(level, pos.x, pos.y + 1.0, pos.z, prizes[random.nextInt(prizes.length)]);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.x, pos.y + 1, pos.z, 20, 0.6, 0.6, 0.6, 0.0);
            }

            case 7 -> { // Teletransporte até o alvo
                level.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 1, pos.z, 40, 0.4, 0.8, 0.4, 0.5);
                if (player instanceof ServerPlayer sp) {
                    sp.teleportTo(level, target.x, target.y, target.z, java.util.Set.<net.minecraft.world.entity.Relative>of(), sp.getYRot(), sp.getXRot(), true);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                        SoundSource.PLAYERS, 1.0F, 1.0F);
            }

            default -> // Explosão fofa (não quebra blocos)
                    level.explode(null, target.x, target.y, target.z, 2.5F, Level.ExplosionInteraction.NONE);
        }
    }
}
