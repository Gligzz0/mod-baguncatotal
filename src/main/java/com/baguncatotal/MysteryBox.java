package com.baguncatotal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** O que acontece quando alguém quebra uma Caixa Misteriosa. */
public final class MysteryBox {
    public static final int OUTCOME_COUNT = 12;

    private MysteryBox() {}

    public static void open(ServerLevel level, Player player, BlockPos pos) {
        RandomSource random = level.getRandom();
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        int roll = random.nextInt(OUTCOME_COUNT);

        level.sendParticles(ParticleTypes.FIREWORK, x, y, z, 40, 0.5, 0.5, 0.5, 0.12);
        level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 1.2F, 1.0F);

        switch (roll) {
            case 0 -> Spawner.drop(level, x, y, z, new ItemStack(Items.DIAMOND, 5));

            case 1 -> {
                Spawner.drop(level, x, y, z, new ItemStack(Items.CAKE));
                Spawner.drop(level, x, y, z, new ItemStack(Items.COOKIE, 3));
            }

            case 2 -> {
                for (int i = 0; i < 6; i++) {
                    Spawner.spawn(level, EntityTypes.CHICKEN,
                            x + (random.nextDouble() - 0.5) * 3.0,
                            y + 5.0 + random.nextDouble() * 2.0,
                            z + (random.nextDouble() - 0.5) * 3.0);
                }
            }

            case 3 -> Spawner.spawn(level, EntityTypes.LIGHTNING_BOLT, x, y, z);

            case 4 -> {
                PrimedTnt tnt = new PrimedTnt(level, x, y, z, player);
                tnt.setFuse(50);
                level.addFreshEntity(tnt);
            }

            case 5 -> {
                for (int i = 0; i < 4; i++) {
                    LivingEntity pig = Spawner.spawn(level, EntityTypes.PIG,
                            x + (random.nextDouble() - 0.5) * 2.0, y, z + (random.nextDouble() - 0.5) * 2.0);
                    if (pig != null) {
                        pig.addEffect(new MobEffectInstance(MobEffects.GLOWING, 1200, 0));
                        pig.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 2));
                    }
                }
            }

            case 6 -> {
                for (int i = 0; i < 3; i++) {
                    LivingEntity cow = Spawner.spawn(level, EntityTypes.COW,
                            x + (random.nextDouble() - 0.5) * 2.0, y, z + (random.nextDouble() - 0.5) * 2.0);
                    if (cow != null) {
                        cow.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 120, 2));
                        cow.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0));
                    }
                }
            }

            case 7 -> ExperienceOrb.award(level, new Vec3(x, y, z), 40);

            case 8 -> Spawner.drop(level, x, y, z, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));

            case 9 -> { // Ovelhas arco-íris (nome "jeb_")
                for (int i = 0; i < 4; i++) {
                    LivingEntity sheep = Spawner.spawn(level, EntityTypes.SHEEP,
                            x + (random.nextDouble() - 0.5) * 2.0, y, z + (random.nextDouble() - 0.5) * 2.0);
                    if (sheep != null) {
                        sheep.setCustomName(Component.literal("jeb_"));
                        sheep.setCustomNameVisible(false);
                    }
                }
            }

            case 10 -> Spawner.drop(level, x, y, z, new ItemStack(ModBlocks.CAIXA_MISTERIOSA, 2));

            default -> {
                Spawner.drop(level, x, y, z, new ItemStack(ModItems.BOMBA_DE_CONFETE, 3));
                level.sendParticles(ParticleTypes.NOTE, x, y + 0.5, z, 30, 1.5, 1.0, 1.5, 1.0);
            }
        }

        player.sendOverlayMessage(Component.translatable("msg.bagunca_total.box." + roll));
    }
}
