package com.baguncatotal;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Funções de ajuda para spawnar coisas e achar bichos por perto. */
public final class Spawner {
    private Spawner() {}

    public static <T extends Entity> T spawn(ServerLevel level, EntityType<T> type, double x, double y, double z) {
        T entity = type.create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) {
            return null;
        }
        entity.setPos(x, y, z);
        level.addFreshEntity(entity);
        return entity;
    }

    /** Cria um zumbi (ou outro mob) sem colocá-lo no mundo ainda. */
    public static Mob spawnUnregistered(ServerLevel level, EntityType<? extends Mob> type) {
        return type.create(level, EntitySpawnReason.TRIGGERED);
    }

    public static void drop(ServerLevel level, double x, double y, double z, ItemStack stack) {
        level.addFreshEntity(new ItemEntity(level, x, y, z, stack));
    }

    /** Seres vivos num raio, sem contar jogadores. */
    public static List<LivingEntity> nearbyMobs(ServerLevel level, Vec3 c, double r) {
        AABB box = new AABB(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r);
        Predicate<LivingEntity> filter = e -> !(e instanceof Player) && e.isAlive();
        return level.getEntitiesOfClass(LivingEntity.class, box, filter);
    }
}
