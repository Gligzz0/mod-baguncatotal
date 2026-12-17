package com.baguncatotal;

import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Dimensão "Reino da Festa": mundo plano de pista de dança, onde todo mundo pula alto. */
public final class ReinoDaFesta {
    private ReinoDaFesta() {}

    public static final ResourceKey<Level> KEY =
            ResourceKey.create(Registries.DIMENSION, BaguncaTotal.id("reino_da_festa"));

    /** Altura em que o jogador fica em pé no piso do Reino (bedrock -64, concreto -63..-61, disco -60). */
    private static final double FLOOR_Y = -59.0;

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(world -> {
            if (!world.dimension().equals(KEY) || world.getGameTime() % 40 != 0) {
                return;
            }
            for (ServerPlayer player : world.players()) {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 100, 1, true, false));
                world.sendParticles(ParticleTypes.FIREWORK, player.getX(), player.getY() + 2, player.getZ(),
                        6, 6.0, 3.0, 6.0, 0.02);
            }
        });
    }

    /** Vai do mundo normal para o Reino (mesmas coordenadas X/Z) e volta. */
    public static void travel(ServerPlayer player, ServerLevel from) {
        boolean insideRealm = from.dimension().equals(KEY);
        ServerLevel destination = from.getServer().getLevel(insideRealm ? Level.OVERWORLD : KEY);
        if (destination == null) {
            player.sendOverlayMessage(Component.translatable("msg.bagunca_total.realm.missing"));
            return;
        }
        double x = player.getX();
        double z = player.getZ();
        double y = insideRealm
                ? destination.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z))
                : FLOOR_Y;

        player.teleportTo(destination, x, y, z, Set.<Relative>of(), player.getYRot(), player.getXRot(), true);
        player.sendOverlayMessage(Component.translatable(
                insideRealm ? "msg.bagunca_total.realm.exit" : "msg.bagunca_total.realm.enter"));
    }
}
