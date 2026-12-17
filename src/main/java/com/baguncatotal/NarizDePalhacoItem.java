package com.baguncatotal;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Nariz de Palhaço: invoca o Rei Palhaço onde você está olhando. */
public class NarizDePalhacoItem extends Item {
    public NarizDePalhacoItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
                player.sendOverlayMessage(Component.translatable("msg.bagunca_total.boss.peaceful"));
                return InteractionResult.FAIL;
            }
            Vec3 where = player.pick(6.0, 0.0F, false).getLocation();
            ReiPalhacoBoss.summon(serverLevel, where);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
