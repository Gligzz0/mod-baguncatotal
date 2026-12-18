package com.baguncatotal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Rei Palhaço: boss feito em cima de um zumbi gigante coroado, com barra de vida,
 * duas fases e ataques com aviso (telegrafados). Usa só o zumbi do jogo, então não precisa de renderer próprio.
 */
public final class ReiPalhacoBoss {
    public static final String TAG = "bagunca_total_rei_palhaco";
    private static final double MAX_HEALTH = 400.0;

    private static final Map<UUID, State> ACTIVE = new HashMap<>();
    private static final java.util.Set<UUID> BOSS_IDS = new java.util.HashSet<>();

    private ReiPalhacoBoss() {}

    private static final class Pending {
        final Vec3 pos;
        final int type; // 0 = bolo-bomba, 1 = raio
        int ticksLeft;

        Pending(Vec3 pos, int type, int ticksLeft) {
            this.pos = pos;
            this.type = type;
            this.ticksLeft = ticksLeft;
        }
    }

    private static final class State {
        final Mob boss;
        final ServerBossEvent bar;
        final List<Pending> pending = new ArrayList<>();
        int cooldown = 100;
        boolean phase2;

        State(Mob boss) {
            this.boss = boss;
            this.bar = new ServerBossEvent(UUID.randomUUID(), Component.translatable("entity.bagunca_total.rei_palhaco"),
                    BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.NOTCHED_10);
        }
    }

    // ------------------------------------------------------------ registro de eventos
    public static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (isBoss(entity)) {
                register((Mob) entity);
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> unregister(entity.getUUID()));
        ServerTickEvents.END_SERVER_TICK.register(server -> tickAll());
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (isBoss(entity) && entity.level() instanceof ServerLevel level) {
                onDeath(level, (Mob) entity);
            }
        });
    }

    private static boolean isBoss(Entity entity) {
        return entity instanceof Mob && (BOSS_IDS.contains(entity.getUUID()) || ACTIVE.containsKey(entity.getUUID()));
    }

    private static void register(Mob boss) {
        ACTIVE.computeIfAbsent(boss.getUUID(), id -> new State(boss));
    }

    private static void unregister(UUID id) {
        State state = ACTIVE.remove(id);
        if (state != null) {
            state.bar.removeAllPlayers();
        }
    }

    // ------------------------------------------------------------ invocação
    public static void summon(ServerLevel level, Vec3 where) {
        Mob boss = Spawner.spawnUnregistered(level, EntityTypes.ZOMBIE);
        if (boss == null) {
            return;
        }
        boss.setPos(where.x, where.y + 0.5, where.z);
        setup(boss);
        level.addFreshEntity(boss); // dispara ENTITY_LOAD, que registra o boss

        level.sendParticles(ParticleTypes.FIREWORK, where.x, where.y + 2, where.z, 150, 2.0, 2.0, 2.0, 0.2);
        level.playSound(null, boss.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0F, 1.2F);
        broadcast(level, boss.position(), 64.0, "msg.bagunca_total.boss.summon");
    }

    private static void setup(Mob boss) {
        set(boss, Attributes.MAX_HEALTH, MAX_HEALTH);
        set(boss, Attributes.ATTACK_DAMAGE, 10.0);
        set(boss, Attributes.MOVEMENT_SPEED, 0.28);
        set(boss, Attributes.KNOCKBACK_RESISTANCE, 0.9);
        set(boss, Attributes.FOLLOW_RANGE, 48.0);
        set(boss, Attributes.SCALE, 2.4);
        set(boss, Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0.0);
        boss.setHealth((float) MAX_HEALTH);

        boss.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
        boss.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.VARINHA_DO_CAOS));
        boss.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,
                MobEffectInstance.INFINITE_DURATION, 0, false, false));
        boss.setCustomName(Component.translatable("entity.bagunca_total.rei_palhaco"));
        boss.setCustomNameVisible(true);
        boss.setCanPickUpLoot(false);
        boss.setPersistenceRequired();
        boss.addTag(TAG);
        BOSS_IDS.add(boss.getUUID());
    }

    private static void set(Mob mob, Holder<Attribute> attribute, double value) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    // ------------------------------------------------------------ tick
    private static void tickAll() {
        for (State state : new ArrayList<>(ACTIVE.values())) {
            Mob boss = state.boss;
            if (boss.isRemoved() || !boss.isAlive() || !(boss.level() instanceof ServerLevel level)) {
                continue;
            }
            long time = level.getGameTime();

            if (time % 10 == 0) {
                state.bar.setProgress(Math.max(0.0F, boss.getHealth() / boss.getMaxHealth()));
            }
            if (time % 20 == 0) {
                for (ServerPlayer player : level.players()) {
                    if (player.distanceToSqr(boss) < 48.0 * 48.0) {
                        state.bar.addPlayer(player);
                    } else {
                        state.bar.removePlayer(player);
                    }
                }
            }

            if (!state.phase2 && boss.getHealth() < boss.getMaxHealth() * 0.5F) {
                startPhase2(level, state);
            }

            tickPending(level, state);

            LivingEntity target = boss.getTarget();
            if (--state.cooldown <= 0 && target != null && target.isAlive() && boss.distanceToSqr(target) < 40.0 * 40.0) {
                attack(level, state, target);
                state.cooldown = (state.phase2 ? 45 : 85) + level.getRandom().nextInt(30);
            }
        }
    }

    private static void startPhase2(ServerLevel level, State state) {
        state.phase2 = true;
        Mob boss = state.boss;
        boss.addEffect(new MobEffectInstance(MobEffects.SPEED, MobEffectInstance.INFINITE_DURATION, 1, false, true));
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, boss.getX(), boss.getY() + 3, boss.getZ(), 30, 2, 1, 2, 0.1);
        level.playSound(null, boss.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0F, 0.7F);
        broadcast(level, boss.position(), 48.0, "msg.bagunca_total.boss.phase2");
    }

    private static void tickPending(ServerLevel level, State state) {
        List<Pending> done = new ArrayList<>();
        for (Pending p : state.pending) {
            p.ticksLeft--;
            if (p.ticksLeft % 3 == 0) { // aviso no chão
                level.sendParticles(p.type == 0 ? ParticleTypes.FLAME : ParticleTypes.ELECTRIC_SPARK,
                        p.pos.x, p.pos.y + 0.2, p.pos.z, 14, 1.8, 0.1, 1.8, 0.0);
            }
            if (p.ticksLeft <= 0) {
                if (p.type == 0) {
                    level.explode(state.boss, p.pos.x, p.pos.y, p.pos.z, 3.5F, Level.ExplosionInteraction.NONE);
                    level.sendParticles(ParticleTypes.FIREWORK, p.pos.x, p.pos.y + 1, p.pos.z, 60, 1.5, 1, 1.5, 0.15);
                } else {
                    Spawner.spawn(level, EntityTypes.LIGHTNING_BOLT, p.pos.x, p.pos.y, p.pos.z);
                }
                done.add(p);
            }
        }
        state.pending.removeAll(done);
    }

    // ------------------------------------------------------------ ataques
    private static void attack(ServerLevel level, State state, LivingEntity target) {
        Mob boss = state.boss;
        RandomSource random = level.getRandom();
        int options = state.phase2 ? 5 : 4;

        switch (random.nextInt(options)) {
            case 0 -> { // Nova de confete: quem estiver perto levita e brilha
                level.sendParticles(ParticleTypes.FIREWORK, boss.getX(), boss.getY() + 2, boss.getZ(),
                        120, 4.0, 2.0, 4.0, 0.2);
                level.playSound(null, boss.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.HOSTILE, 2.0F, 0.8F);
                for (ServerPlayer player : level.players()) {
                    if (player.distanceToSqr(boss) < 12.0 * 12.0) {
                        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 1));
                        player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                    }
                }
            }
            case 1 -> { // Palhacinhos: zumbis bebês brilhantes
                int count = state.phase2 ? 4 : 2;
                for (int i = 0; i < count; i++) {
                    Mob minion = Spawner.spawnUnregistered(level, EntityTypes.ZOMBIE);
                    if (minion != null) {
                        minion.setPos(boss.getX() + (random.nextDouble() - 0.5) * 6.0, boss.getY(),
                                boss.getZ() + (random.nextDouble() - 0.5) * 6.0);
                        minion.setBaby(true);
                        minion.addEffect(new MobEffectInstance(MobEffects.GLOWING, 600, 0));
                        level.addFreshEntity(minion);
                    }
                }
            }
            case 2 -> { // Salto em direção ao alvo
                Vec3 dir = target.position().subtract(boss.position()).multiply(1, 0, 1).normalize();
                boss.setDeltaMovement(dir.x * 1.0, 0.9, dir.z * 1.0);
                level.playSound(null, boss.blockPosition(), SoundEvents.SLIME_JUMP, SoundSource.HOSTILE, 2.0F, 0.5F);
            }
            case 3 -> state.pending.add(new Pending(target.position(), 0, 25)); // bolo-bomba
            default -> state.pending.add(new Pending(target.position(), 1, 30)); // raio (só na fase 2)
        }
    }

    // ------------------------------------------------------------ morte
    private static void onDeath(ServerLevel level, Mob boss) {
        Vec3 p = boss.position();
        ExperienceOrb.award(level, p, 500);
        Spawner.drop(level, p.x, p.y + 1, p.z, new ItemStack(Items.DIAMOND, 8));
        Spawner.drop(level, p.x, p.y + 1, p.z, new ItemStack(Items.NETHER_STAR, 1));
        Spawner.drop(level, p.x, p.y + 1, p.z, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2));
        Spawner.drop(level, p.x, p.y + 1, p.z, new ItemStack(Items.EXPERIENCE_BOTTLE, 24));
        Spawner.drop(level, p.x, p.y + 1, p.z, new ItemStack(ModItems.BOMBA_DE_CONFETE, 12));
        Spawner.drop(level, p.x, p.y + 1, p.z, new ItemStack(ModBlocks.CAIXA_MISTERIOSA, 3));
        Spawner.drop(level, p.x, p.y + 1, p.z, new ItemStack(ModBlocks.BLOCO_DISCO, 8));
        Spawner.drop(level, p.x, p.y + 1, p.z, new ItemStack(ModItems.NARIZ_DE_PALHACO, 1));

        level.sendParticles(ParticleTypes.FIREWORK, p.x, p.y + 2, p.z, 250, 3.0, 3.0, 3.0, 0.25);
        level.playSound(null, boss.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.HOSTILE, 2.0F, 1.0F);
        broadcast(level, p, 64.0, "msg.bagunca_total.boss.death");
        unregister(boss.getUUID());
    }

    private static void broadcast(ServerLevel level, Vec3 center, double range, String key) {
        for (ServerPlayer player : level.players()) {
            if (player.position().distanceToSqr(center) < range * range) {
                player.sendSystemMessage(Component.translatable(key));
            }
        }
    }
}
